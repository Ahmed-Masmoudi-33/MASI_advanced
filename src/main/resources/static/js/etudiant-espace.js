(function () {
  const panel = document.getElementById("stage-panel");
  if (!panel) return;
  const stageId = Number(panel.dataset.stageId);

  const btnA = document.getElementById("btn-avancement");
  if (btnA) {
    btnA.onclick = async () => {
      try {
        await Api.post("/api/avancements", {
          stageId,
          description: document.getElementById("a-desc").value,
          dateDeclaration: document.getElementById("a-date").value,
          statut: document.getElementById("a-statut").value,
        });
        location.reload();
      } catch (e) {
        Ui.show("msg", e.message, true);
      }
    };
  }

  const btnL = document.getElementById("btn-livrable");
  if (btnL) {
    btnL.onclick = async () => {
      try {
        await Api.post("/api/livrables", {
          stageId,
          titre: document.getElementById("l-titre").value,
          description: document.getElementById("l-desc").value,
          lien: document.getElementById("l-lien").value,
          dateDepot: document.getElementById("l-date").value,
        });
        location.reload();
      } catch (e) {
        Ui.show("msg", e.message, true);
      }
    };
  }
})();
