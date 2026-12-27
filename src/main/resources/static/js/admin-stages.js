document.getElementById("btn-save").onclick = async () => {
  Ui.hide("msg");
  const body = {
    sujet: document.getElementById("sujet").value,
    description: document.getElementById("description").value,
    anneeUniversitaire: document.getElementById("annee").value,
    dateDebut: document.getElementById("debut").value,
    dateFin: document.getElementById("fin").value,
    statut: document.getElementById("statut").value,
    etudiantId: Number(document.getElementById("etudiantId").value),
    enseignantId: Number(document.getElementById("enseignantId").value),
    entrepriseId: Number(document.getElementById("entrepriseId").value),
  };
  const id = document.getElementById("edit-id").value;
  try {
    if (id) await Api.put("/api/stages/" + id, body);
    else await Api.post("/api/stages", body);
    Ui.show("msg", "Stage enregistré.", false);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
};

document.getElementById("btn-reset").onclick = () => {
  document.getElementById("edit-id").value = "";
};

document.getElementById("btn-affect").onclick = async () => {
  try {
    await Api.patch("/api/stages/" + document.getElementById("aff-stage").value + "/enseignant", {
      enseignantId: Number(document.getElementById("aff-enseignant").value),
    });
    Ui.show("msg", "Affectation effectuée.", false);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
};

function editStage(row) {
  document.getElementById("edit-id").value = row.dataset.id;
  document.getElementById("sujet").value = row.dataset.sujet;
  document.getElementById("description").value = row.dataset.description;
  document.getElementById("annee").value = row.dataset.annee;
  document.getElementById("debut").value = row.dataset.debut;
  document.getElementById("fin").value = row.dataset.fin;
  document.getElementById("statut").value = row.dataset.statut;
  document.getElementById("etudiantId").value = row.dataset.etudiant;
  document.getElementById("enseignantId").value = row.dataset.enseignant;
  document.getElementById("entrepriseId").value = row.dataset.entreprise;
}

async function removeStage(btn) {
  try {
    await Api.del("/api/stages/" + btn.dataset.id);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
}
