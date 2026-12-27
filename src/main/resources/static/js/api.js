window.Api = (function () {
  function csrfToken() {
    // The meta token is XOR-masked for Thymeleaf forms. Fetch sends the
    // unmasked token from the XSRF-TOKEN cookie in its request header.
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    if (match) {
      return decodeURIComponent(match[1]);
    }
    const meta = document.querySelector('meta[name="_csrf"]');
    if (meta && meta.getAttribute("content")) {
      return meta.getAttribute("content");
    }
    return "";
  }

  function csrfHeader() {
    const meta = document.querySelector('meta[name="_csrf_header"]');
    if (meta && meta.getAttribute("content")) {
      return meta.getAttribute("content");
    }
    return "X-XSRF-TOKEN";
  }

  async function request(method, url, body) {
    const headers = { Accept: "application/json" };
    const token = csrfToken();
    if (token) {
      headers[csrfHeader()] = token;
    }
    const options = { method, headers, credentials: "same-origin" };
    if (body !== undefined) {
      headers["Content-Type"] = "application/json";
      options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    const text = await response.text();
    let data = null;
    if (text) {
      try {
        data = JSON.parse(text);
      } catch {
        data = text;
      }
    }
    if (!response.ok) {
      const message =
        (data && data.message) ||
        (typeof data === "string" ? data : null) ||
        "Erreur HTTP " + response.status;
      const error = new Error(message);
      error.status = response.status;
      error.payload = data;
      throw error;
    }
    return data;
  }

  return {
    get: (url) => request("GET", url),
    post: (url, body) => request("POST", url, body),
    put: (url, body) => request("PUT", url, body),
    patch: (url, body) => request("PATCH", url, body),
    del: (url) => request("DELETE", url),
  };
})();

window.Ui = (function () {
  function show(id, text, isError) {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = "flash " + (isError ? "flash-error" : "flash-ok");
    el.textContent = text;
    el.classList.remove("hidden");
  }

  function hide(id) {
    const el = document.getElementById(id);
    if (!el) return;
    el.classList.add("hidden");
    el.textContent = "";
  }

  return { show, hide };
})();
