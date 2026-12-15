/*
 * dsfr-faces-richfaces-compat : objet RichFaces minimal.
 *
 * - RichFaces.component(id) pour #{rich:component('id')}.show() & co. Délègue à l'API dsfr-faces
 *   (DsfrFaces.component, chargée par dsfr:head) : show() / hide() (popupPanel), switchToItem(nom)
 *   (tabPanel, accordion), switchPanel() (collapsiblePanel).
 * - RichFaces.ajax.send / poll : requêtes de a4j:jsFunction et a4j:poll (faces.ajax.request standard).
 * - a4j:status : bascule start / stop / error sur les événements faces.ajax.
 * - rich:componentControl : RichFaces.ui.ComponentControl.execute.
 * - rich:focus : focus au chargement et après chaque mise à jour ajax du marqueur.
 * - a4j:push : RichFaces.push.event, appelé par le websocket standard (f:websocket).
 * - rich:jQuery : RichFaces.jQuery, si l'application charge jQuery (non fourni).
 */
(function () {
  'use strict';
  var RichFaces = window.RichFaces = window.RichFaces || {};
  RichFaces.component = function (id) {
    return window.DsfrFaces ? window.DsfrFaces.component(id) : null;
  };
  RichFaces.$ = RichFaces.component;

  // ------------------------------------------------------------------ requests (a4j:jsFunction, a4j:poll)

  /** Ajax request with the element of the component as source (it must be inside a form). */
  function send(id, options) {
    var element = document.getElementById(id);
    if (element && window.faces) {
      window.faces.ajax.request(element, null, options);
    }
  }

  var polls = {}; // id -> {timer, generation}

  /**
   * (Re)starts the poll of the element id: next request in `interval` ms, then again once each request has
   * completed. Called by the inline script of the poll, so a re-rendered poll applies its new state.
   */
  function poll(id, interval, enabled, ontimer, options) {
    var state = polls[id] || (polls[id] = { generation: 0 });
    clearTimeout(state.timer);
    var generation = ++state.generation;
    if (!enabled) {
      return;
    }
    state.timer = setTimeout(function () {
      if (!document.getElementById(id) || state.generation !== generation) {
        return; // removed from the page, or re-rendered meanwhile
      }
      if (ontimer && ontimer() === false) {
        poll(id, interval, enabled, ontimer, options);
        return;
      }
      var request = {};
      Object.keys(options).forEach(function (key) { request[key] = options[key]; });
      function next(data) {
        // not re-rendered by the response: schedule the next request ourselves
        if (state.generation === generation) {
          poll(id, interval, enabled, ontimer, options);
        }
        return data;
      }
      request.onevent = function (data) {
        if (options.onevent) {
          options.onevent(data);
        }
        if (data.status === 'success') {
          next(data);
        }
      };
      request.onerror = function (data) {
        if (options.onerror) {
          options.onerror(data);
        }
        next(data);
      };
      send(id, request);
    }, interval);
  }

  RichFaces.ajax = { send: send, poll: poll };

  // ------------------------------------------------------------------ a4j:push

  /**
   * Event of the websocket of an a4j:push (dataavailable, subscribed, error): runs the code of its data
   * attribute with the element as `this` and `event.rf.data` (the message, or the close code).
   */
  function pushEvent(id, name, data) {
    var element = document.getElementById(id);
    var code = element && element.getAttribute('data-on' + name);
    if (code) {
      new Function('event', code).call(element, { type: name, rf: { data: data }, data: data });
    }
  }

  RichFaces.push = { event: pushEvent };

  // ------------------------------------------------------------------ rich:jQuery

  /** fn(jQuery) if the application loads jQuery (dsfr-faces does not), else a warning. */
  function jQueryCall(fn) {
    if (!window.jQuery) {
      if (window.console) {
        window.console.warn('rich:jQuery : jQuery n\'est pas chargé par la page, appel ignoré');
      }
      return undefined;
    }
    return fn(window.jQuery);
  }

  /**
   * rich:jQuery: with an event, binds handler(event) to the selection; otherwise handler($, selection) runs the
   * query. At DOMContentLoaded, or at once (timing="immediate").
   */
  function jQuery(selector, event, handler, immediate) {
    function run() {
      jQueryCall(function ($) {
        var selection = $(selector);
        if (event) {
          selection.on(event, handler);
        } else {
          handler($, selection);
        }
      });
    }
    if (immediate || document.readyState !== 'loading') {
      run();
    } else {
      document.addEventListener('DOMContentLoaded', run);
    }
  }

  RichFaces.jQuery = jQuery;
  RichFaces.jQueryCall = jQueryCall;

  // ------------------------------------------------------------------ rich:componentControl

  /** Calls parameters.operation(params…) on the API of each target (ids, then CSS selector). */
  function execute(event, parameters) {
    if (parameters.onbeforeoperation) {
      var result = parameters.onbeforeoperation(event);
      if (result === false || result === 'false' || result === 0) {
        return;
      }
    }
    var ids = (parameters.target || []).slice();
    if (parameters.selector) {
      var found = document.querySelectorAll(parameters.selector);
      for (var i = 0; i < found.length; i++) {
        if (found[i].id) {
          ids.push(found[i].id);
        }
      }
    }
    ids.forEach(function (id) {
      var api = RichFaces.component(id);
      var method = api && api[parameters.operation];
      if (typeof method === 'function') {
        method.apply(api, parameters.params || []);
      } else if (window.console) {
        window.console.warn('rich:componentControl : opération « ' + parameters.operation
          + ' » non disponible sur ' + id);
      }
    });
  }

  RichFaces.ui = RichFaces.ui || {};
  RichFaces.ui.ComponentControl = { execute: execute };

  // ------------------------------------------------------------------ rich:focus

  var FIELDS = 'input:not([type=hidden]):not([type=submit]):not([type=button]):not([type=reset])'
    + ':not([type=image]):not([disabled]):not([readonly]), select:not([disabled]), textarea:not([disabled])'
    + ':not([readonly])';
  var focusedBeforeAjax = null;

  function visible(element) {
    return !!(element.offsetWidth || element.offsetHeight || element.getClientRects().length);
  }

  function first(root, selector) {
    var all = root.querySelectorAll(selector);
    for (var i = 0; i < all.length; i++) {
      if (visible(all[i])) {
        return all[i];
      }
    }
    return null;
  }

  function applyFocus(marker, afterAjax) {
    marker.dsfrFocusApplied = true;
    var scope = marker.getAttribute('data-rich-focus');
    var root = scope ? document.getElementById(scope) : document;
    if (!root) {
      return;
    }
    var target = null;
    if (afterAjax && marker.getAttribute('data-preserve') === 'true' && focusedBeforeAjax) {
      target = document.getElementById(focusedBeforeAjax);
    }
    if (!target && marker.getAttribute('data-validation-aware') !== 'false') {
      // invalid inputs known by the server, then fields marked invalid in the page
      var ids = (marker.getAttribute('data-invalid') || '').split(' ');
      for (var i = 0; i < ids.length && !target; i++) {
        var element = ids[i] ? document.getElementById(ids[i]) : null;
        if (element) {
          target = element.matches(FIELDS) ? element : first(element, FIELDS);
        }
      }
      if (!target) {
        target = first(root, '[aria-invalid="true"]');
      }
    }
    if (!target) {
      target = first(root, FIELDS);
    }
    if (target) {
      target.focus();
    }
  }

  /** Markers not handled yet: those of the page, then those inserted by an ajax update. */
  function applyNewFocus(afterAjax) {
    var markers = document.querySelectorAll('[data-rich-focus]');
    for (var i = 0; i < markers.length; i++) {
      if (!markers[i].dsfrFocusApplied) {
        applyFocus(markers[i], afterAjax);
      }
    }
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () { applyNewFocus(false); });
  } else {
    applyNewFocus(false);
  }

  // ------------------------------------------------------------------ a4j:status

  function statuses(name) {
    var all = document.querySelectorAll('[data-a4j-status]');
    var result = [];
    for (var i = 0; i < all.length; i++) {
      if (all[i].getAttribute('data-a4j-status') === name) {
        result.push(all[i]);
      }
    }
    return result;
  }

  function run(element, callback, data) {
    var code = element.getAttribute('data-' + callback);
    if (code) {
      new Function('event', 'data', code).call(element, data, data);
    }
  }

  function show(element, state) {
    var parts = element.querySelectorAll('[data-a4j-status-state]');
    var target = state;
    if (state === 'error' && !element.querySelector('[data-a4j-status-state="error"]')) {
      target = 'stop';
    }
    for (var i = 0; i < parts.length; i++) {
      if (parts[i].closest('[data-a4j-status]') === element) {
        parts[i].hidden = parts[i].getAttribute('data-a4j-status-state') !== target;
      }
    }
  }

  /** Name of the status of a request: status="…" of its source (set by the request onevent), or "". */
  function statusName(data) {
    return (data.source && data.source.dsfrA4jStatus) || '';
  }

  function onEvent(data) {
    if (data.status === 'begin') {
      focusedBeforeAjax = document.activeElement && document.activeElement.id ? document.activeElement.id : null;
    } else if (data.status === 'success') {
      applyNewFocus(true);
    }
    if (data.status === 'begin') {
      // the onevent of the request (which names its status) may run after the global listeners
      Promise.resolve().then(function () {
        statuses(statusName(data)).forEach(function (element) {
          show(element, 'start');
          run(element, 'onstart', data);
        });
      });
    } else if (data.status === 'success') {
      statuses(statusName(data)).forEach(function (element) {
        show(element, 'stop');
        run(element, 'onsuccess', data);
        run(element, 'onstop', data);
      });
    }
  }

  function onError(data) {
    statuses(statusName(data)).forEach(function (element) {
      show(element, 'error');
      run(element, 'onerror', data);
      run(element, 'onstop', data);
    });
  }

  var installed = false;

  function install() {
    if (installed || !window.faces || !window.faces.ajax) {
      return;
    }
    installed = true;
    window.faces.ajax.addOnEvent(onEvent);
    window.faces.ajax.addOnError(onError);
  }

  install();
  if (!installed) {
    document.addEventListener('DOMContentLoaded', install);
  }
})();
