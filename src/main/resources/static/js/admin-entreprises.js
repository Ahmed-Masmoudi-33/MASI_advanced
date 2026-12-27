document.getElementById("btn-save").onclick = async () => {
  Ui.hide("msg");
  const body = {
    nom: document.getElementById("nom").value,
    adresse: document.getElementById("adresse").value,
    telephone: document.getElementById("telephone").value,
    email: document.getElementById("email").value,
  };
  const id = document.getElementById("edit-id").value;
  try {
    if (id) await Api.put("/api/entreprises/" + id, body);
    else await Api.post("/api/entreprises", body);
    Ui.show("msg", "Enregistré.", false);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
};

document.getElementById("btn-reset").onclick = () => {
  ["edit-id", "nom", "adresse", "telephone", "email"].forEach((id) => {
    document.getElementById(id).value = "";
  });
};

function editEntreprise(btn) {
  document.getElementById("edit-id").value = btn.dataset.id;
  document.getElementById("nom").value = btn.dataset.nom;
  document.getElementById("adresse").value = btn.dataset.adresse;
  document.getElementById("telephone").value = btn.dataset.telephone;
  document.getElementById("email").value = btn.dataset.email;
}

async function removeEntreprise(btn) {
  try {
    await Api.del("/api/entreprises/" + btn.dataset.id);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
}
