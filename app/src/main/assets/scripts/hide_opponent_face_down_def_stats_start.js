(function () {
  // onPageFinished can fire more than once: stop the previous run instead of stacking observers.
  if (window.__siroccoHideOpponentFaceDownDefStats) {
    window.__siroccoHideOpponentFaceDownDefStats.stop();
  }

  //attribut contenant les stats à cacher de la carte. sa présence marque l'élément comme « caché par le script ».
  var ORIGINAL_TEXT_ATTR = 'data-sirocco-original-text';

  // faceDownOpponentDefenseZoneText : recuperer le lieux de la stat en utilisant sa position sur l'ecran
  function faceDownOpponentDefenseZoneText(card) {
    // récupère les infos de la carte dans le jquery.
    var d = $(card).data();
    if (!d || !d.face_down || !d.inDEF) return null;

    //récupère les infos de la carte dans le html. doit chercher les stats par la position de la carte
    var r = card.getBoundingClientRect();
    for (var n = 1; n <= 5; n++) {
      var el = document.getElementById('om' + n + '_txt');
      if (!el) continue;
      var er = el.getBoundingClientRect();
      var ex = er.x + er.width / 2;
      var ey = er.y + er.height / 2;
      if (ex >= r.x && ex <= r.x + r.width && ey >= r.y && ey <= r.y + r.height) {
        return el;
      }
    }
    return null;
  }

  function restore(txtEl) {
    //récupère l'ancien texte dans l'attribut
    txtEl.textContent = txtEl.getAttribute(ORIGINAL_TEXT_ATTR);
    //puis retire cet attribut devenu inutile
    txtEl.removeAttribute(ORIGINAL_TEXT_ATTR);
  }

  function restoreAll() {
    document.querySelectorAll('[' + ORIGINAL_TEXT_ATTR + ']').forEach(restore);
  }

  //La fonction qui parcours la page pour effacer les stats
  // oufaire reafficher les stats qu'il ne faut plus cacher
  var sweepCount = 0;
  var sweepLog = setInterval(function () {
    if (sweepCount > 4) console.log('[SiroccoDiag] sweeps/s=' + sweepCount);
    sweepCount = 0;
  }, 1000);

  function sweep() {
    sweepCount++;
    var stillHidden = new Set();

    //part 1 : hide face down monsters
    document.querySelectorAll('#field > .card').forEach(function (card) {
      var txtEl = faceDownOpponentDefenseZoneText(card);
      if (!txtEl) return;

      stillHidden.add(txtEl);
      // Non-empty: duel.js has written this zone's stats again, maybe for another card.
      // range les vraies stats dans un attribut HTML de l'élément au moment où il les cache.
      if (txtEl.textContent !== '') {
        txtEl.setAttribute(ORIGINAL_TEXT_ATTR, txtEl.textContent);
      }
      //puis efface le texte avec les stats
      txtEl.textContent = '';
    });

    // part 2 Searches for any cards no longer hidden .
    document.querySelectorAll('[' + ORIGINAL_TEXT_ATTR + ']').forEach(function (txtEl) {
      if (!stillHidden.has(txtEl)) restore(txtEl);
    });
  }

  //Ces lignes relancent sweep() quand quelque chose change sur le plateau de jeu.
  //field est le lieu où les cartes sont posés sur le terrain
  //  - childList : un enfant direct est ajouté ou retiré. C'est le cas quand une carte arrive sur le terrain ou le quitte.
  //  - subtree : la surveillance s'étend à tous les descendants, pas seulement aux enfants directs.
  //  - attributes : un attribut change, par exemple style ou class. C'est le cas quand une carte bouge, est retournée ou passe en attaque.
  // Animations mutate #field on every frame: at most one sweep per frame for those.
  var pendingFrame = 0;
  function scheduleSweep() {
    if (!pendingFrame) pendingFrame = requestAnimationFrame(function () {
      pendingFrame = 0;
      sweep();
    });
  }

  var fieldObserver = new MutationObserver(scheduleSweep);
  var field = document.getElementById('field');
  if (field) fieldObserver.observe(field, { childList: true, subtree: true, attributes: true });

  // Synchronous: a write made inside duel.js's own requestAnimationFrame would otherwise be painted once.
  var statsObserver = new MutationObserver(sweep);
  var stats = document.getElementById('field_stats');
  if (stats) statsObserver.observe(stats, { childList: true, subtree: true, characterData: true });

  // Safety net for changes the observers miss.
  var safetyInterval = setInterval(scheduleSweep, 500);
  sweep();

    //définie la fonction qui sera appelée dans STOP
  window.__siroccoHideOpponentFaceDownDefStats = {
    stop: function () {
      fieldObserver.disconnect();
      statsObserver.disconnect();
      clearInterval(safetyInterval);
      cancelAnimationFrame(pendingFrame);
      clearInterval(sweepLog);
      restoreAll();
    }
  };
})();
