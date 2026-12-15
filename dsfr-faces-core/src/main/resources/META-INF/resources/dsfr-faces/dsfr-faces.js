/*
 * dsfr-faces : API JavaScript des composants (chargée par dsfr:head).
 *
 *   DsfrFaces.component('form-popup').show()           // dsfr:popupPanel (modale)
 *   DsfrFaces.component('form-popup').hide()
 *   DsfrFaces.component('form-tabs').switchToItem('b')  // dsfr:tabPanel, dsfr:accordion, dsfr:togglePanel
 *                                                      // ('@first', '@prev', '@next', '@last' aussi)
 *   DsfrFaces.component('form-panel').switchPanel()     // dsfr:collapsiblePanel
 *   DsfrFaces.component('form-pb').setValue(40)         // dsfr:progressBar (getValue, enable, disable aussi)
 *   DsfrFaces.component('form-menu').show(event)        // dsfr:contextMenu (hide aussi)
 *   DsfrFaces.component('form-pl').add()                // dsfr:pickList (addAll, remove, removeAll, up,
 *                                                      // down, upTop, downBottom ; dsfr:orderingList : les 4 derniers)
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
    if (target !== current && element.hasAttribute('data-dsfr-faces-notify')) {
      notify(element.id, element.getAttribute('data-dsfr-faces-notify'));
    }
  }

  /**
   * Tells the server about a switch done in the browser (toggle panel, accordion, collapsible panel, tree
   * node), for its listeners (itemChangeListener, panelToggleListener...): ajax request decoding the
   * component only (DsfrPartialViewContext), rendering render (ids) and the ajaxRendered components.
   */
  function notify(id, render) {
    var element = document.getElementById(id);
    if (!element || !window.faces || !element.closest('form')) {
      return;
    }
    var values = {};
    values['fr.gouv.dsfr.notify'] = id;
    window.faces.ajax.request(element, null, { execute: id, render: render || '@none', params: values });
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
    } else if (element.hasAttribute('data-dsfr-faces-pick-list')) {
      ['add', 'addAll', 'remove', 'removeAll'].forEach(function (action) {
        api[action] = function () { pickListAction(element, action); };
      });
      api.up = function () { pickListAction(element, 'up'); };
      api.down = function () { pickListAction(element, 'down'); };
      api.upTop = function () { pickListAction(element, 'top'); };
      api.downBottom = function () { pickListAction(element, 'bottom'); };
    } else if (element.hasAttribute('data-dsfr-faces-context-menu')) {
      api.show = function (event) { showContextMenu(element, event); };
      api.hide = function () { element.hidden = true; };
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
    closeContextMenus(item || !target || !target.closest ? null : target.closest('[data-dsfr-faces-context-menu]'),
      false);
  });
  document.addEventListener('keydown', function (event) {
    if (event.key !== 'Escape' || !event.target || !event.target.closest) {
      return;
    }
    if (event.target.closest('.dsfr-faces-dropdown')) {
      closeDropdowns(null, true);
    }
    if (event.target.closest('[data-dsfr-faces-context-menu]')) {
      closeContextMenus(null, true);
    }
  });

  // ------------------------------------------------------------------ dsfr:contextMenu

  /** Target of a context menu: element of its data attribute, else its parent element. */
  function contextTarget(menu) {
    var id = menu.getAttribute('data-dsfr-faces-context-menu');
    return (id && document.getElementById(id)) || menu.parentElement;
  }

  /** Hides the open context menus but `keep`; focusBack: focus back where it was before opening. */
  function closeContextMenus(keep, focusBack) {
    var open = document.querySelectorAll('[data-dsfr-faces-context-menu]:not([hidden])');
    for (var i = 0; i < open.length; i++) {
      if (open[i] === keep) {
        continue;
      }
      open[i].hidden = true;
      var back = open[i].dsfrReturnFocus;
      if (focusBack && back && document.body.contains(back)) {
        back.focus();
      }
    }
  }

  /** Opens the menu at the pointer (or under its target, from the keyboard), focus on the first item. */
  function showContextMenu(menu, event) {
    if (menu.getAttribute('data-disabled') === 'true') {
      return;
    }
    closeDropdowns(null, false);
    closeContextMenus(menu, false);
    menu.dsfrReturnFocus = document.activeElement;
    menu.hidden = false;
    var x;
    var y;
    if (event && (event.clientX || event.clientY)) {
      x = event.clientX;
      y = event.clientY;
    } else {
      var rect = contextTarget(menu).getBoundingClientRect();
      x = rect.left;
      y = rect.bottom;
    }
    menu.style.left = Math.max(0, Math.min(x, window.innerWidth - menu.offsetWidth - 4)) + 'px';
    menu.style.top = Math.max(0, Math.min(y, window.innerHeight - menu.offsetHeight - 4)) + 'px';
    var first = menu.querySelector('a[href], button:not([disabled])');
    if (first) {
      first.focus();
    }
  }

  function onContextEvent(event) {
    var menus = document.querySelectorAll('[data-dsfr-faces-context-menu]');
    for (var i = 0; i < menus.length; i++) {
      var menu = menus[i];
      var target = contextTarget(menu);
      if (menu.getAttribute('data-show-event') === event.type && target && target.contains(event.target)
        && !menu.contains(event.target)) {
        event.preventDefault();
        showContextMenu(menu, event);
        return;
      }
    }
  }

  var contextEvents = {};

  /** One document listener per show event used by the context menus of the page. */
  function listenContextMenus() {
    var menus = document.querySelectorAll('[data-dsfr-faces-context-menu]');
    for (var i = 0; i < menus.length; i++) {
      var type = menus[i].getAttribute('data-show-event') || 'contextmenu';
      if (!contextEvents[type]) {
        contextEvents[type] = true;
        document.addEventListener(type, onContextEvent);
      }
    }
  }

  // ------------------------------------------------------------------ dsfr:pickList, dsfr:orderingList

  function selectedOptions(select) {
    return Array.prototype.filter.call(select.options, function (o) { return o.selected; });
  }

  function moveOptions(options, to) {
    options.forEach(function (o) { to.appendChild(o); });
  }

  /** Moves the selected options: top, up, down or bottom. */
  function reorder(select, action) {
    var selected = selectedOptions(select);
    if (action === 'top') {
      for (var i = selected.length - 1; i >= 0; i--) {
        select.insertBefore(selected[i], select.firstChild);
      }
    } else if (action === 'bottom') {
      moveOptions(selected, select);
    } else if (action === 'up') {
      selected.forEach(function (o) {
        var previous = o.previousElementSibling;
        if (previous && !previous.selected) {
          select.insertBefore(o, previous);
        }
      });
    } else if (action === 'down') {
      selected.slice().reverse().forEach(function (o) {
        var next = o.nextElementSibling;
        if (next && !next.selected) {
          select.insertBefore(next, o);
        }
      });
    }
  }

  /** Hidden fields of the value from the chosen list, then change on the marker (client behaviors). */
  function syncPickList(root) {
    var target = root.querySelector('[data-list="target"]');
    var values = root.querySelector('.dsfr-faces-pick-list__values');
    var name = values.getAttribute('data-name');
    values.textContent = '';
    Array.prototype.forEach.call(target.options, function (o) {
      var input = document.createElement('input');
      input.type = 'hidden';
      input.name = name;
      input.value = o.value;
      values.appendChild(input);
    });
    var marker = root.querySelector('[data-dsfr-faces-list-marker]');
    if (marker) {
      marker.dispatchEvent(new Event('change'));
    }
  }

  function pickListAction(root, action) {
    var source = root.querySelector('[data-list="source"]');
    var target = root.querySelector('[data-list="target"]');
    if (action === 'add') {
      moveOptions(selectedOptions(source), target);
    } else if (action === 'addAll') {
      moveOptions(Array.prototype.slice.call(source.options), target);
    } else if (action === 'remove') {
      moveOptions(selectedOptions(target), source);
    } else if (action === 'removeAll') {
      moveOptions(Array.prototype.slice.call(target.options), source);
    } else {
      reorder(target, action);
    }
    syncPickList(root);
  }

  document.addEventListener('click', function (event) {
    var button = event.target && event.target.closest ? event.target.closest('[data-dsfr-faces-list-action]') : null;
    var root = button ? button.closest('[data-dsfr-faces-pick-list]') : null;
    if (root && root.getAttribute('data-disabled') !== 'true') {
      pickListAction(root, button.getAttribute('data-dsfr-faces-list-action'));
    }
  });
  // double click on an item of a pick list: moves it to the other list
  document.addEventListener('dblclick', function (event) {
    var option = event.target && event.target.closest ? event.target.closest('option') : null;
    var select = option ? option.closest('select[data-list]') : null;
    var root = select ? select.closest('[data-dsfr-faces-pick-list]') : null;
    if (!root || !root.querySelector('[data-list="source"]') || root.getAttribute('data-disabled') === 'true') {
      return;
    }
    option.selected = true;
    pickListAction(root, select.getAttribute('data-list') === 'source' ? 'add' : 'remove');
  });

  // ------------------------------------------------------------------ dsfr:tree

  function treeOf(element) {
    return element.closest('[data-dsfr-faces-tree]');
  }

  /** Keys of the expanded nodes of the tree in its hidden field. */
  function syncTreeExpanded(tree) {
    var keys = [];
    var toggles = tree.querySelectorAll('.dsfr-faces-tree__toggle[aria-expanded="true"]');
    for (var i = 0; i < toggles.length; i++) {
      if (treeOf(toggles[i]) === tree) {
        keys.push(toggles[i].closest('[data-key]').getAttribute('data-key'));
      }
    }
    var input = tree.querySelector('input[name="' + tree.id + '-expanded"]');
    if (input) {
      input.value = keys.join(' ');
    }
  }

  /** Selects a node: hidden field, aria-current, then client (nothing more), ajax or server request. */
  function selectTreeNode(tree, link, event) {
    var previous = tree.querySelectorAll('.dsfr-faces-tree__label[aria-current]');
    for (var i = 0; i < previous.length; i++) {
      if (treeOf(previous[i]) === tree) {
        previous[i].removeAttribute('aria-current');
        previous[i].classList.remove('dsfr-faces-tree__label--selected');
      }
    }
    link.setAttribute('aria-current', 'true');
    link.classList.add('dsfr-faces-tree__label--selected');
    var input = tree.querySelector('input[name="' + tree.id + '-selection"]');
    if (input) {
      input.value = link.getAttribute('data-dsfr-faces-tree-select');
    }
    var mode = tree.getAttribute('data-dsfr-faces-tree');
    var form = tree.closest('form');
    if (mode === 'server' && form) {
      form.submit();
    } else if (mode === 'ajax' && window.faces) {
      var code = tree.getAttribute('data-onselectionchange');
      if (code) {
        new Function('event', code).call(tree, event);
      } else {
        window.faces.ajax.request(tree, event, { execute: tree.id, render: tree.id });
      }
    }
  }

  document.addEventListener('click', function (event) {
    var target = event.target;
    if (!target || !target.closest) {
      return;
    }
    var toggle = target.closest('.dsfr-faces-tree__toggle');
    if (toggle && treeOf(toggle)) {
      var open = toggle.getAttribute('aria-expanded') !== 'true';
      toggle.setAttribute('aria-expanded', String(open));
      var children = document.getElementById(toggle.getAttribute('aria-controls'));
      if (children) {
        children.hidden = !open;
      }
      var tree = treeOf(toggle);
      syncTreeExpanded(tree);
      if (tree.hasAttribute('data-dsfr-faces-notify')) {
        notify(tree.id, tree.getAttribute('data-dsfr-faces-notify'));
      }
      return;
    }
    var link = target.closest('[data-dsfr-faces-tree-select]');
    if (link && treeOf(link)) {
      event.preventDefault();
      selectTreeNode(treeOf(link), link, event);
    }
  });

  // ------------------------------------------------------------------ dsfr:collapsibleSubTableToggler

  document.addEventListener('click', function (event) {
    var button = event.target && event.target.closest ? event.target.closest('.dsfr-faces-subtable-toggler') : null;
    if (!button) {
      return;
    }
    var open = button.getAttribute('aria-expanded') !== 'true';
    button.setAttribute('aria-expanded', String(open));
    (button.getAttribute('aria-controls') || '').split(/\s+/).forEach(function (id) {
      var row = id ? document.getElementById(id) : null;
      if (row) {
        row.hidden = !open;
      }
    });
  });

  // ------------------------------------------------------------------ dsfr:dragSource, dsfr:dropTarget

  var dragging = null; // {id: client id of the drag source, type}
  var dropZoneCount = 0;

  /** Makes the parents of the drag sources draggable and focusable, and those of the drop targets zones. */
  function prepareDragDrop() {
    var sources = document.querySelectorAll('[data-dsfr-faces-drag-source]');
    for (var i = 0; i < sources.length; i++) {
      var element = sources[i].parentElement;
      if (!element || element.getAttribute('data-dsfr-faces-draggable') === sources[i].id) {
        continue;
      }
      element.setAttribute('data-dsfr-faces-draggable', sources[i].id);
      element.draggable = true;
      element.classList.add('dsfr-faces-draggable');
      if (!element.hasAttribute('tabindex') && !element.matches('a[href], button, input, select, textarea')) {
        element.tabIndex = 0;
      }
      if (!element.id) {
        element.id = sources[i].id + '-element';
      }
      element.setAttribute('aria-describedby', dragHelp().id);
    }
    var targets = document.querySelectorAll('[data-dsfr-faces-drop-target]');
    for (var j = 0; j < targets.length; j++) {
      var zone = targets[j].parentElement;
      if (zone) {
        zone.setAttribute('data-dsfr-faces-drop-zone', targets[j].id);
        zone.classList.add('dsfr-faces-drop-zone');
      }
    }
  }

  /** Instructions for keyboard users, shared by all the draggable elements. */
  function dragHelp() {
    var help = document.getElementById('dsfr-faces-drag-help');
    if (!help) {
      help = document.createElement('span');
      help.id = 'dsfr-faces-drag-help';
      help.className = 'fr-sr-only';
      help.textContent = 'Élément déplaçable : Entrée ou Espace pour choisir où le déposer.';
      document.body.appendChild(help);
    }
    return help;
  }

  function sourceOf(element) {
    var draggable = element && element.closest ? element.closest('[data-dsfr-faces-draggable]') : null;
    var marker = draggable ? document.getElementById(draggable.getAttribute('data-dsfr-faces-draggable')) : null;
    return marker ? { element: draggable, marker: marker } : null;
  }

  function dropAccepts(marker, type) {
    var accepted = (marker.getAttribute('data-dsfr-faces-drop-target') || '').split(/[\s,]+/).filter(Boolean);
    if (!accepted.length || accepted.indexOf('@all') >= 0) {
      return true;
    }
    return accepted.indexOf('@none') < 0 && accepted.indexOf(type) >= 0;
  }

  function zoneMarker(element) {
    var zone = element && element.closest ? element.closest('[data-dsfr-faces-drop-zone]') : null;
    return zone ? document.getElementById(zone.getAttribute('data-dsfr-faces-drop-zone')) : null;
  }

  function highlightZones(type) {
    var zones = document.querySelectorAll('[data-dsfr-faces-drop-zone]');
    for (var i = 0; i < zones.length; i++) {
      var marker = document.getElementById(zones[i].getAttribute('data-dsfr-faces-drop-zone'));
      zones[i].classList.toggle('dsfr-faces-drop-zone--accept', type !== null && !!marker && dropAccepts(marker, type));
      zones[i].classList.remove('dsfr-faces-drop-zone--over');
    }
  }

  /** Ajax request of a drop: the drop target as source, the drag source client id as parameter. */
  function dropRequest(marker, dragId, event) {
    if (!window.faces) {
      return;
    }
    var params = {};
    params['fr.gouv.dsfr.drag'] = dragId;
    var options = {
      execute: (marker.id + ' ' + (marker.getAttribute('data-execute') || '')).trim(),
      render: marker.getAttribute('data-render') || '@none',
      params: params
    };
    var oncomplete = marker.getAttribute('data-oncomplete');
    if (oncomplete) {
      options.onevent = function (data) {
        if (data.status === 'success') {
          new Function('event', oncomplete).call(marker, data);
        }
      };
    }
    window.faces.ajax.request(marker, event, options);
  }

  document.addEventListener('dragstart', function (event) {
    var source = sourceOf(event.target);
    if (!source) {
      return;
    }
    dragging = { id: source.marker.id, type: source.marker.getAttribute('data-dsfr-faces-drag-source') };
    event.dataTransfer.effectAllowed = 'move';
    event.dataTransfer.setData('text/plain', dragging.id);
    var indicator = document.getElementById(source.marker.getAttribute('data-indicator') || '');
    if (indicator && event.dataTransfer.setDragImage) {
      event.dataTransfer.setDragImage(indicator, 10, 10);
    }
    highlightZones(dragging.type);
  });
  document.addEventListener('dragend', function () {
    dragging = null;
    highlightZones(null);
  });
  document.addEventListener('dragover', function (event) {
    var marker = zoneMarker(event.target);
    if (dragging && marker && dropAccepts(marker, dragging.type)) {
      event.preventDefault();
      event.dataTransfer.dropEffect = 'move';
      marker.parentElement.classList.add('dsfr-faces-drop-zone--over');
    }
  });
  document.addEventListener('dragleave', function (event) {
    var marker = zoneMarker(event.target);
    if (marker && !marker.parentElement.contains(event.relatedTarget)) {
      marker.parentElement.classList.remove('dsfr-faces-drop-zone--over');
    }
  });
  document.addEventListener('drop', function (event) {
    var marker = zoneMarker(event.target);
    if (!dragging || !marker || !dropAccepts(marker, dragging.type)) {
      return;
    }
    event.preventDefault();
    var id = dragging.id;
    dragging = null;
    highlightZones(null);
    dropRequest(marker, id, event);
  });

  /** Name of a drop zone in the keyboard list: label, else its first heading, else its number. */
  function zoneLabel(marker) {
    var label = marker.getAttribute('data-label');
    if (label) {
      return label;
    }
    var zone = marker.parentElement;
    var container = zone.closest('.fr-card, .fr-tile, section, fieldset') || zone;
    var heading = container.querySelector('h1, h2, h3, h4, h5, h6, .fr-card__title, legend, caption');
    return heading && heading.textContent.trim() ? heading.textContent.trim() : 'Zone ' + (++dropZoneCount);
  }

  /**
   * Keyboard alternative: Enter or Space on a draggable element lists the zones accepting it. Opened on keyup:
   * opened on keydown, the same key would activate the first zone, focused meanwhile.
   */
  document.addEventListener('keydown', function (event) {
    var source = (event.key === 'Enter' || event.key === ' ') ? sourceOf(event.target) : null;
    if (source && event.target === source.element) {
      event.preventDefault(); // no scrolling with Space
    }
  });
  document.addEventListener('keyup', function (event) {
    if (event.key !== 'Enter' && event.key !== ' ') {
      return;
    }
    var source = sourceOf(event.target);
    if (!source || event.target !== source.element) {
      return;
    }
    event.preventDefault();
    var type = source.marker.getAttribute('data-dsfr-faces-drag-source');
    var old = document.getElementById('dsfr-faces-drop-chooser');
    if (old) {
      old.remove();
    }
    var chooser = document.createElement('div');
    chooser.id = 'dsfr-faces-drop-chooser';
    chooser.className = 'dsfr-faces-context-menu';
    chooser.setAttribute('data-dsfr-faces-context-menu', source.element.id);
    chooser.setAttribute('role', 'group');
    chooser.setAttribute('aria-label', 'Déposer dans');
    var list = document.createElement('ul');
    list.className = 'dsfr-faces-dropdown__list';
    var markers = document.querySelectorAll('[data-dsfr-faces-drop-target]');
    for (var i = 0; i < markers.length; i++) {
      if (!dropAccepts(markers[i], type)) {
        continue;
      }
      (function (marker) {
        var item = document.createElement('li');
        var button = document.createElement('button');
        button.type = 'button';
        button.className = 'fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__item';
        button.textContent = 'Déposer dans : ' + zoneLabel(marker);
        button.addEventListener('click', function () {
          dropRequest(marker, source.marker.id, null);
        });
        item.appendChild(button);
        list.appendChild(item);
      })(markers[i]);
    }
    chooser.appendChild(list);
    chooser.hidden = true;
    document.body.appendChild(chooser);
    showContextMenu(chooser, null);
  });

  // ------------------------------------------------------------------ dsfr:hotKey

  var KEY_NAMES = {
    left: 'arrowleft', right: 'arrowright', up: 'arrowup', down: 'arrowdown', return: 'enter', enter: 'enter',
    esc: 'escape', escape: 'escape', space: ' ', del: 'delete', 'delete': 'delete', backspace: 'backspace',
    tab: 'tab', home: 'home', end: 'end', pageup: 'pageup', pagedown: 'pagedown', insert: 'insert'
  };

  function hotKeyMatches(spec, event) {
    var parts = spec.toLowerCase().split('+').map(function (p) { return p.trim(); }).filter(Boolean);
    var key = parts.pop();
    if (!key) {
      return false;
    }
    var wanted = KEY_NAMES[key] || key;
    if ((event.key || '').toLowerCase() !== wanted) {
      return false;
    }
    return ['ctrl', 'alt', 'shift', 'meta'].every(function (m) {
      return event[m + 'Key'] === (parts.indexOf(m) >= 0);
    });
  }

  function isTextField(element) {
    return element && element.matches && (element.isContentEditable
      || element.matches('textarea, input:not([type]), input[type=text], input[type=search], input[type=email],'
        + ' input[type=password], input[type=tel], input[type=url], input[type=number], input[type=date]'));
  }

  function onHotKey(event) {
    var markers = document.querySelectorAll('[data-dsfr-faces-hotkey]');
    for (var i = 0; i < markers.length; i++) {
      var marker = markers[i];
      var code = marker.getAttribute('data-on' + event.type);
      if (!code || !hotKeyMatches(marker.getAttribute('data-dsfr-faces-hotkey'), event)) {
        continue;
      }
      var selector = marker.getAttribute('data-selector');
      if (selector && !(event.target && event.target.closest && event.target.closest(selector))) {
        continue;
      }
      if (isTextField(event.target) && marker.getAttribute('data-enabled-in-input') !== 'true') {
        continue;
      }
      if (marker.getAttribute('data-prevent-default') !== 'false') {
        event.preventDefault();
      }
      new Function('event', code).call(marker, event);
    }
  }

  document.addEventListener('keydown', onHotKey);
  document.addEventListener('keyup', onHotKey);

  // ------------------------------------------------------------------ dsfr:fileUpload

  var uploadCounts = {};

  /** Error of the browser checks in the messages of the group (empty text: clears them). */
  function uploadMessage(group, text) {
    var messages = document.getElementById(group.id + '-messages');
    if (!messages) {
      return;
    }
    messages.textContent = '';
    if (text) {
      var p = document.createElement('p');
      p.className = 'fr-message fr-message--error';
      p.textContent = text;
      messages.appendChild(p);
    }
  }

  function accepts(accepted, file) {
    var name = file.name.toLowerCase();
    var type = (file.type || '').toLowerCase();
    return !accepted.length || accepted.some(function (t) {
      if (t.charAt(0) === '.') {
        return name.slice(-t.length) === t;
      }
      return t.slice(-2) === '/*' ? type.indexOf(t.slice(0, -1)) === 0 : type === t;
    });
  }

  /**
   * Files chosen: checks the formats and the number, then sends them by an ajax request (multipart form,
   * execute and render the group), then runs the uploadcomplete behaviors.
   */
  function onUploadChange(event) {
    var input = event.target;
    var group = input && input.closest ? input.closest('[data-dsfr-faces-file-upload]') : null;
    if (!group || input.type !== 'file' || !input.files || !input.files.length || !window.faces || !input.form) {
      return;
    }
    var id = group.id;
    var files = Array.prototype.slice.call(input.files);
    var accepted = (group.getAttribute('data-accepted') || '').split(',').filter(Boolean);
    var rejected = files.filter(function (f) { return !accepts(accepted, f); });
    if (rejected.length) {
      var onrejected = group.getAttribute('data-ontyperejected');
      if (onrejected) {
        new Function('event', onrejected).call(group, event);
      }
      uploadMessage(group, 'Format de fichier non accepté : '
        + rejected.map(function (f) { return f.name; }).join(', '));
      input.value = '';
      return;
    }
    var max = parseInt(group.getAttribute('data-max-files'), 10);
    var count = uploadCounts[id] || 0;
    if (max > 0 && count + files.length > max) {
      uploadMessage(group, max === 1 ? 'Un seul fichier peut être ajouté.'
        : 'Au plus ' + max + ' fichiers peuvent être ajoutés.');
      input.value = '';
      return;
    }
    uploadMessage(group, null);
    input.form.enctype = 'multipart/form-data';
    input.form.encoding = 'multipart/form-data';
    window.faces.ajax.request(input, event, {
      execute: id,
      render: id,
      onevent: function (data) {
        if (data.status !== 'success') {
          return;
        }
        uploadCounts[id] = count + files.length;
        var current = document.getElementById(id);
        var code = current && current.getAttribute('data-onuploadcomplete');
        if (code) {
          new Function('event', code).call(current, { type: 'uploadcomplete' });
        }
      }
    });
  }

  document.addEventListener('change', onUploadChange);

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
    listenContextMenus();
    prepareDragDrop();
    linkTooltips();
    showNotifications();
    startProgressBars();
  }

  window.DsfrFaces = { component: component, params: params, notify: notify };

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
