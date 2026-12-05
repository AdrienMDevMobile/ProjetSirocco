package m.adrien.projetsirocco.replay.script

// #field_stats shows the real ATK/DEF of the opponent's face-down defense monsters. There is no
// DOM container per zone: #om{N}_txt is matched to its card by position.
object HideOpponentFaceDownDefStatsScript {

    // onPageFinished can fire more than once: stop the previous run instead of stacking observers.
    const val START = """
        (function () {
          if (window.__siroccoHideOpponentFaceDownDefStats) {
            window.__siroccoHideOpponentFaceDownDefStats.stop();
          }

          var ORIGINAL_TEXT_ATTR = 'data-sirocco-original-text';

          function faceDownOpponentDefenseZoneText(card) {
            var d = $(card).data();
            if (!d || !d.face_down || !d.inDEF) return null;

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

          function restoreAll() {
            document.querySelectorAll('[' + ORIGINAL_TEXT_ATTR + ']').forEach(function (txtEl) {
              txtEl.textContent = txtEl.getAttribute(ORIGINAL_TEXT_ATTR);
              txtEl.removeAttribute(ORIGINAL_TEXT_ATTR);
            });
          }

          function sweep() {
            var stillHidden = new Set();

            document.querySelectorAll('#field > .card').forEach(function (card) {
              var txtEl = faceDownOpponentDefenseZoneText(card);
              if (!txtEl) return;

              stillHidden.add(txtEl);
              // Non-empty: duel.js has written this zone's stats again, maybe for another card.
              if (txtEl.textContent !== '') {
                txtEl.setAttribute(ORIGINAL_TEXT_ATTR, txtEl.textContent);
              }
              txtEl.textContent = '';
            });

            document.querySelectorAll('[' + ORIGINAL_TEXT_ATTR + ']').forEach(function (txtEl) {
              if (!stillHidden.has(txtEl)) {
                txtEl.textContent = txtEl.getAttribute(ORIGINAL_TEXT_ATTR);
                txtEl.removeAttribute(ORIGINAL_TEXT_ATTR);
              }
            });
          }

          var fieldObserver = new MutationObserver(sweep);
          var field = document.getElementById('field');
          if (field) fieldObserver.observe(field, { childList: true, subtree: true, attributes: true });

          var statsObserver = new MutationObserver(sweep);
          var stats = document.getElementById('field_stats');
          if (stats) statsObserver.observe(stats, { childList: true, subtree: true, characterData: true });

          var safetyInterval = setInterval(sweep, 500);
          sweep();

          window.__siroccoHideOpponentFaceDownDefStats = {
            stop: function () {
              fieldObserver.disconnect();
              statsObserver.disconnect();
              clearInterval(safetyInterval);
              restoreAll();
            }
          };
        })();
    """

    const val STOP = """
        if (window.__siroccoHideOpponentFaceDownDefStats) {
          window.__siroccoHideOpponentFaceDownDefStats.stop();
          window.__siroccoHideOpponentFaceDownDefStats = null;
        }
    """
}