function initPersonnesPage(endpoint) {
  window.__endpoint = endpoint;
  document.getElementById("btn-save").onclick = async () => {
    Ui.hide("msg");
    const body = {
      nom: document.getElementById("nom").value,
      prenom: document.getElementById("prenom").value,
      email: document.getElementById("email").value,
    };
    const id = document.getElementById("edit-id").value;
    try {
      if (id) await Api.put(endpoint + "/" + id, body);
      else await Api.post(endpoint, body);
      Ui.show("msg", "Enregistré.", false);
      location.reload();
    } catch (e) {
      Ui.show("msg", e.message, true);
    }
  };
  document.getElementById("btn-reset").onclick = () => {
    document.getElementById("edit-id").value = "";
    document.getElementById("nom").value = "";
    document.getElementById("prenom").value = "";
    document.getElementById("email").value = "";
  };
}

function editRow(btn) {
  document.getElementById("edit-id").value = btn.dataset.id;
  document.getElementById("nom").value = btn.dataset.nom;
  document.getElementById("prenom").value = btn.dataset.prenom;
  document.getElementById("email").value = btn.dataset.email;
}

async function removeRow(btn) {
  try {
    await Api.del(window.__endpoint + "/" + btn.dataset.id);
    Ui.show("msg", "Supprimé.", false);
    location.reload();
  } catch (e) {
    Ui.show("msg", e.message, true);
  }
}
