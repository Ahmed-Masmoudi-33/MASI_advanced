function initReunions() {
  document.getElementById("btn-save").onclick = async () => {
    const dateHeure = document.getElementById("dateHeure").value;
    try {
      await Api.post("/api/reunions", {
        stageId: Number(document.getElementById("stageId").value),
        dateHeure: dateHeure.length === 16 ? dateHeure + ":00" : dateHeure,
        compteRendu: document.getElementById("compteRendu").value,
      });
      location.reload();
    } catch (e) {
      Ui.show("msg", e.message, true);
    }
  };
}

function initObservations() {
  document.getElementById("btn-save").onclick = async () => {
    try {
      await Api.post("/api/observations", {
        stageId: Number(document.getElementById("stageId").value),
        dateObservation: document.getElementById("dateObservation").value,
        contenu: document.getElementById("contenu").value,
      });
      location.reload();
    } catch (e) {
      Ui.show("msg", e.message, true);
    }
  };
}

async function delReunion(btn) {
  try {
    await Api.del("/api/reunions/" + btn.dataset.id);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
}

async function validerAvancement(btn) {
  try {
    await Api.patch("/api/avancements/" + btn.dataset.id + "/validation");
    Ui.show("msg", "Avancement validé.", false);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
}

async function validerLivrable(btn) {
  try {
    await Api.patch("/api/livrables/" + btn.dataset.id + "/validation");
    Ui.show("msg", "Livrable validé.", false);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
}
