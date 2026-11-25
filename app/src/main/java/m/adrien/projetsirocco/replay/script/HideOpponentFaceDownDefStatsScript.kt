package m.adrien.projetsirocco.replay.script

// Version embarquée du script scripts/duelingbook/hide-opponent-facedown-def-stats.js
// (à maintenir en parallèle). Masque la fuite d'ATK/DEF des monstres adverses
// posés face cachée en défense dans #field_stats (#om1_txt..#om5_txt) — la
// carte elle-même est bien cachée (.cardfront en display:none), mais ce
// panneau affiche quand même le texte "ATK/DEF" réel.
//
// Il n'existe pas de conteneur DOM par zone (#om1..#om5) : la correspondance
// carte -> #om{N}_txt se fait par position (le centre de #om{N}_txt tombe
// dans le rectangle de la carte correspondante) — validé en direct sur le
// replay https://www.duelingbook.com/replay?id=1338518-84361721.
object HideOpponentFaceDownDefStatsScript {

    // Idempotent : repart d'un état propre si déjà injecté (évite d'empiler
    // plusieurs MutationObserver si onPageFinished se déclenche plusieurs fois).
    const val START = """
        (function () {
          if (window.__siroccoHideOpponentFaceDownDefStats) {
            window.__siroccoHideOpponentFaceDownDefStats.stop();
          }

          var ORIGINAL_TEXT_ATTR = 'data-sirocco-original-text';

          function faceDownOpponentDefenseZoneText(card) {
            var d = ${'$'}(card).data();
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
              if (!txtEl.hasAttribute(ORIGINAL_TEXT_ATTR)) {
                txtEl.setAttribute(ORIGINAL_TEXT_ATTR, txtEl.textContent);
              }
              txtEl.textContent = '';
            });

            // Restaure tout élément masqué qui ne doit plus l'être (carte
            // retournée, détruite, déplacée...).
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

          var safetyInterval = setInterval(sweep, 500); // filet de sécurité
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