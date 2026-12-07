/*
 * dsfr-faces : API JavaScript des composants (chargée par dsfr:head).
 *
 *   DsfrFaces.component('form-popup').show()           // dsfr:popupPanel (modale)
 *   DsfrFaces.component('form-popup').hide()
 *   DsfrFaces.component('form-tabs').switchToItem('b')  // dsfr:tabPanel, dsfr:accordion, dsfr:togglePanel
 *                                                      // ('@first', '@prev', '@next', '@last' aussi)
 *   DsfrFaces.component('form-panel').switchPanel()     // dsfr:collapsiblePanel
 *   DsfrFaces.component('form-pb').setValue(40)         // dsfr:progressBar (getValue, enable, disable aussi)
 *
 *   DsfrFaces.params(element, {nom: valeur})          // paramètres calculés dans le navigateur
 *                                                      // (a4j:param noEscape="true"), ajoutés au
 *                                                      // formulaire le temps d'une requête
 *
 * S'appuie sur l'API JS du DSFR (dsfr(element).modal...) et sur les boutons rendus par les composants,
 * qui gardent ainsi leur état (champ caché, requête ajax des onglets).
 */
(function () {
  'use strict';

  /** Runs fn(instance) once the DSFR instance of the element exists (DSFR starts asynchronously). */
  function whenDsfr(element, key, fn, tries) {
    var api = window.dsfr && window.dsfr(element);
    var instance = api && api[key];
    if (instance) {
      fn(instance);
    } else if ((tries === undefined ? 50 : tries) > 0) {
      setTimeout(function () { whenDsfr(element, key, fn, (tries === undefined ? 50 : tries) - 1); }, 100);
    }
  }

  /**
   * Item name from a RichFaces target: a name, or @first / @prev / @next / @last relative to the current item
   * (names: item names in order; @next on the last item stays there, unless cycled).
   */
  function targetItem(names, current, target, cycled) {
    var index = names.indexOf(current);
    var last = names.length - 1;
    switch (target) {
      case '@first': return names[0];
      case '@last': return names[last];
      case '@prev': return names[index <= 0 ? (cycled ? last : 0) : index - 1];
      case '@next': return names[index < 0 ? 0 : (index >= last ? (cycled ? 0 : last) : index + 1)];
      default: return target;
    }
  }

  /** Items of a component: elements carrying the attribute, not those of a nested component. */
  function ownItems(element, attribute) {
    var all = element.querySelectorAll('[' + attribute + ']');
    var own = [];
    for (var i = 0; i < all.length; i++) {
      if (all[i].parentElement.closest('.fr-tabs, .fr-accordions-group, [data-dsfr-faces-toggle-panel]') === element) {
        own.push(all[i]);
      }
    }
    return own;
  }

  function clickItem(element, name) {
    var buttons = ownItems(element, 'data-dsfr-faces-item');
    var names = buttons.map(function (b) { return b.getAttribute('data-dsfr-faces-item'); });
    var current = '';
    buttons.forEach(function (b) {
      if (b.getAttribute('aria-selected') === 'true' || b.getAttribute('aria-expanded') === 'true') {
        current = b.getAttribute('data-dsfr-faces-item');
      }
    });
    var target = targetItem(names, current, name, false);
    for (var i = 0; i < buttons.length; i++) {
      if (names[i] === target) {
        buttons[i].click();
        return;
      }
    }
  }

  /** dsfr:togglePanel: shows the target item, stores it in the hidden field. */
  function toggleItem(element, name) {
    var items = ownItems(element, 'data-dsfr-faces-toggle-item');
    var names = items.map(function (item) { return item.getAttribute('data-dsfr-faces-toggle-item'); });
    var hidden = document.getElementById(element.id + '-active');
    var current = hidden ? hidden.value : '';
    var target = targetItem(names, current, name, element.getAttribute('data-dsfr-faces-toggle-panel') === 'true');
    if (names.indexOf(target) < 0) {
      return;
    }
    items.forEach(function (item, i) { item.hidden = names[i] !== target; });
    if (hidden) {
      hidden.value = target;
    }
  }

  function component(id) {
    var element = document.getElementById(id);
    if (!element) {
      return null;
    }
    var api = { element: element };
    if (element.classList.contains('fr-modal')) {
      api.show = function () { whenDsfr(element, 'modal', function (m) { m.disclose(); }); };
      api.hide = function () { whenDsfr(element, 'modal', function (m) { m.conceal(); }); };
    } else if (element.classList.contains('fr-tabs') || element.classList.contains('fr-accordions-group')) {
      api.switchToItem = function (name) { clickItem(element, name); };
    } else if (element.hasAttribute('data-dsfr-faces-toggle-panel')) {
      api.switchToItem = function (name) { toggleItem(element, name); };
    } else if (element.hasAttribute('data-dsfr-faces-progress-bar')) {
      api.setValue = function (value) { setProgress(element, value); };
      api.getValue = function () { return parseFloat(element.getAttribute('data-value')); };
      api.enable = function () { element.setAttribute('data-enabled', 'true'); startProgressBars(); };
      api.disable = function () { element.setAttribute('data-enabled', 'false'); };
      api.isEnabled = function () { return element.getAttribute('data-enabled') === 'true'; };
    } else if (element.classList.contains('fr-accordion')) {
      api.switchPanel = function () {
        var button = element.querySelector('.fr-accordion__btn');
        if (button) {
          button.click();
        }
      };
    }
    return api;
  }

  /** dsfr:popupPanel show="true": open once the page or the ajax update is in place. */
  function openShown(root) {
    var dialogs = (root || document).querySelectorAll('dialog.fr-modal[data-dsfr-faces-show="true"]');
    for (var i = 0; i < dialogs.length; i++) {
      (function (dialog) {
        whenDsfr(dialog, 'modal', function (m) { m.disclose(); });
      })(dialogs[i]);
    }
  }

  // An ajax update replacing an open modal would close it: reopen the modals open before the request.
  var openBeforeAjax = [];

  function onAjaxEvent(data) {
    if (data.status === 'begin') {
      openBeforeAjax = [];
      var open = document.querySelectorAll('dialog.fr-modal[open], dialog.fr-modal.fr-modal--opened');
      for (var i = 0; i < open.length; i++) {
        if (open[i].id) {
          openBeforeAjax.push(open[i].id);
        }
      }
    } else if (data.status === 'success') {
      openBeforeAjax.forEach(function (id) {
        var dialog = document.getElementById(id);
        if (dialog && !dialog.hasAttribute('open')) {
          whenDsfr(dialog, 'modal', function (m) { m.disclose(); });
        }
      });
      openBeforeAjax = [];
      openShown();
      refresh();
    }
  }

  /**
   * Adds hidden fields to the form of the element for the request about to be sent (faces.ajax.request
   * serializes the form synchronously), then removes them.
   */
  function params(element, values) {
    var form = element && element.closest ? element.closest('form') : null;
    if (!form) {
      return;
    }
    var added = [];
    Object.keys(values).forEach(function (name) {
      var input = document.createElement('input');
      input.type = 'hidden';
      input.name = name;
      input.value = values[name] === null || values[name] === undefined ? '' : String(values[name]);
      form.appendChild(input);
      added.push(input);
    });
    setTimeout(function () {
      added.forEach(function (input) { input.remove(); });
    }, 0);
  }

  // ------------------------------------------------------------------ dsfr:autocomplete

  /**
   * Ajax modes: once minChars characters are typed, asks the server for the suggestions of the prefix
   * (DsfrPartialViewContext answers with the datalist only). cachedAjax / lazyClient: one request per prefix
   * of minChars characters, the browser filters the list further; ajax: a request per change.
   */
  function onAutocompleteInput(event) {
    var input = event.target;
    if (!input || !input.getAttribute || !input.hasAttribute('data-dsfr-faces-autocomplete')) {
      return;
    }
    var mode = input.getAttribute('data-mode');
    if (mode === 'client' || !window.faces) {
      return;
    }
    var min = parseInt(input.getAttribute('data-min-chars'), 10) || 0;
    var value = input.value;
    clearTimeout(input.dsfrAutocompleteTimer);
    if (value.length < min) {
      return;
    }
    var key = mode === 'ajax' ? value : value.substring(0, Math.max(min, 1));
    if (key === input.dsfrAutocompleteKey) {
      return;
    }
    input.dsfrAutocompleteTimer = setTimeout(function () {
      input.dsfrAutocompleteKey = key;
      var id = input.getAttribute('data-dsfr-faces-autocomplete');
      var params = {};
      params['fr.gouv.dsfr.autocomplete'] = id;
      window.faces.ajax.request(input, null, { execute: id, render: '@none', params: params });
    }, 150);
  }

  document.addEventListener('input', onAutocompleteInput);

  // ------------------------------------------------------------------ dsfr:progressBar

  /** Shows the part of the value (initial facet, bar, finish facet) and updates the bar and its label. */
  function setProgress(element, value) {
    var min = parseFloat(element.getAttribute('data-min'));
    var max = parseFloat(element.getAttribute('data-max'));
    value = parseFloat(value);
    if (isNaN(value)) {
      return;
    }
    element.setAttribute('data-value', String(value));
    var initial = element.querySelector(':scope > .dsfr-faces-progress-bar__initial');
    var finish = element.querySelector(':scope > .dsfr-faces-progress-bar__finish');
    var state = value < min ? 'initial' : (value >= max ? 'finish' : 'progress');
    var shown = (state === 'initial' && !initial) || (state === 'finish' && !finish) ? 'progress' : state;
    if (initial) {
      initial.hidden = shown !== 'initial';
    }
    if (finish) {
      finish.hidden = shown !== 'finish';
    }
    var part = element.querySelector(':scope > .dsfr-faces-progress-bar__progress');
    part.hidden = shown !== 'progress';
    var bar = part.querySelector('progress');
    var position = Math.min(Math.max(value, min), max) - min;
    bar.value = position;
    bar.textContent = position + ' / ' + (max - min);
    var template = element.getAttribute('data-label');
    if (template) {
      var label = part.querySelector('.dsfr-faces-progress-bar__label');
      label.textContent = template.replace(/\{value\}/g, String(value))
        .replace(/\{minValue\}/g, String(min)).replace(/\{maxValue\}/g, String(max));
    }
  }

  /**
   * Ajax progress bars: while enabled and not finished, re-renders the bar every interval ms (ajax request
   * with the bar as source, execute and render; behavior event "begin" for a4j:ajax event="begin"). The
   * re-rendered bar is a new element: the next request is scheduled by the scan after the update.
   */
  function startProgressBars() {
    var bars = document.querySelectorAll('[data-dsfr-faces-progress-bar="ajax"]');
    for (var i = 0; i < bars.length; i++) {
      (function (bar) {
        if (bar.dsfrProgressTimer || !window.faces) {
          return;
        }
        var interval = parseInt(bar.getAttribute('data-interval'), 10) || 1000;
        bar.dsfrProgressTimer = setTimeout(function () {
          bar.dsfrProgressTimer = null;
          var finished = parseFloat(bar.getAttribute('data-value')) >= parseFloat(bar.getAttribute('data-max'));
          if (!document.body.contains(bar) || bar.getAttribute('data-enabled') !== 'true' || finished) {
            return;
          }
          window.faces.ajax.request(bar, null, {
            execute: bar.id, render: bar.id, params: { 'jakarta.faces.behavior.event': 'begin' }
          });
        }, interval);
        if (bar.getAttribute('data-enabled') !== 'true') {
          clearTimeout(bar.dsfrProgressTimer);
          bar.dsfrProgressTimer = null;
        }
      })(bars[i]);
    }
  }

  // ------------------------------------------------------------------ dsfr:notify, dsfr:notifyMessages

  /** Container of the notifications of a stack (dsfr:notifyStack), or of the default stack (top right). */
  function notifyStack(id) {
    var stack = id ? document.getElementById(id) : null;
    if (!stack) {
      stack = document.getElementById('dsfr-faces-notify-stack');
      if (!stack) {
        stack = document.createElement('div');
        stack.id = 'dsfr-faces-notify-stack';
        stack.className = 'dsfr-faces-notify-stack dsfr-faces-notify-stack--top-right';
        stack.setAttribute('data-method', 'first');
        var items = document.createElement('div');
        items.className = 'dsfr-faces-notify-stack__items';
        items.setAttribute('aria-live', 'polite');
        stack.appendChild(items);
        document.body.appendChild(stack);
      }
    }
    return stack;
  }

  /** Copies the alerts of the placeholders not shown yet (new page, ajax update) into their stack. */
  function showNotifications() {
    var placeholders = document.querySelectorAll('[data-dsfr-faces-notify]');
    for (var i = 0; i < placeholders.length; i++) {
      var placeholder = placeholders[i];
      if (placeholder.dsfrShown) {
        continue;
      }
      placeholder.dsfrShown = true;
      var stack = notifyStack(placeholder.getAttribute('data-stack'));
      var items = stack.querySelector('.dsfr-faces-notify-stack__items');
      var first = stack.getAttribute('data-method') !== 'last';
      var stay = parseInt(placeholder.getAttribute('data-stay-time'), 10);
      var sticky = placeholder.getAttribute('data-sticky') === 'true';
      var alerts = placeholder.querySelectorAll('.fr-alert');
      for (var j = 0; j < alerts.length; j++) {
        var alert = alerts[j].cloneNode(true);
        alert.classList.add('dsfr-faces-notification');
        if (first) {
          items.insertBefore(alert, items.firstChild);
        } else {
          items.appendChild(alert);
        }
        if (!sticky) {
          (function (a) {
            setTimeout(function () { a.remove(); }, isNaN(stay) ? 8000 : stay);
          })(alert);
        }
      }
    }
  }

  document.addEventListener('click', function (event) {
    var button = event.target && event.target.closest
      ? event.target.closest('.dsfr-faces-notification .fr-btn--close') : null;
    if (button) {
      button.closest('.dsfr-faces-notification').remove();
    }
  });

  // ------------------------------------------------------------------ dsfr:dropDownMenu

  /** Closes the open dropdown menus, except the one containing `keep`. */
  function closeDropdowns(keep, focusButton) {
    var open = document.querySelectorAll('.dsfr-faces-dropdown__btn[aria-expanded="true"]');
    for (var i = 0; i < open.length; i++) {
      var button = open[i];
      if (keep && button.parentElement.contains(keep)) {
        continue;
      }
      var menu = document.getElementById(button.getAttribute('aria-controls'));
      whenDsfr(menu, 'collapse', function (c) { c.conceal(); });
      if (focusButton) {
        button.focus();
      }
    }
  }

  // a click outside closes the menus; a click on an item closes its menu too (after its own handler)
  document.addEventListener('click', function (event) {
    var target = event.target;
    var item = target && target.closest ? target.closest('.dsfr-faces-dropdown__item') : null;
    closeDropdowns(item ? null : target, false);
  });
  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape' && event.target && event.target.closest && event.target.closest('.dsfr-faces-dropdown')) {
      closeDropdowns(null, true);
    }
  });

  // ------------------------------------------------------------------ dsfr:tooltip

  /** Links each tooltip to its target (aria-describedby); the DSFR JavaScript observes the attribute. */
  function linkTooltips() {
    var tooltips = document.querySelectorAll('[data-dsfr-faces-tooltip]');
    for (var i = 0; i < tooltips.length; i++) {
      var tooltip = tooltips[i];
      var targetId = tooltip.getAttribute('data-dsfr-faces-tooltip');
      var target = targetId ? document.getElementById(targetId) : tooltip.parentElement;
      if (!target || !tooltip.id) {
        continue;
      }
      var ids = (target.getAttribute('aria-describedby') || '').split(/\s+/).filter(Boolean);
      if (ids.indexOf(tooltip.id) < 0) {
        ids.push(tooltip.id);
        target.setAttribute('aria-describedby', ids.join(' '));
      }
    }
  }

  /** After the page load and each ajax update. */
  function refresh() {
    linkTooltips();
    showNotifications();
    startProgressBars();
  }

  window.DsfrFaces = { component: component, params: params };

  function start() {
    openShown();
    refresh();
    if (window.faces && window.faces.ajax) {
      window.faces.ajax.addOnEvent(onAjaxEvent);
    }
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', start);
  } else {
    start();
  }
})();
