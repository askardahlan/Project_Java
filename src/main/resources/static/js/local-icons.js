(() => {
  if (document.documentElement.dataset.localIconsReady === "true") return;
  document.documentElement.dataset.localIconsReady = "true";

  const scriptUrl = document.currentScript?.src || window.location.href;
  const spriteUrl = new URL("../icons.svg", scriptUrl).href;
  const knownIcons = new Set([
    "add", "assessment", "event_busy", "fact_check", "inventory_2",
    "inventory", "local_shipping", "logout", "mail", "manage_accounts",
    "menu", "move_to_inbox", "notifications", "notifications_active",
    "open_in_new", "outbox", "point_of_sale", "restaurant_menu",
    "restaurant", "local_drink", "category", "space_dashboard",
    "storefront", "task_alt", "warehouse", "warning", "schedule"
  ]);

  const renderIcons = () => {
    document.querySelectorAll(".material-symbols-outlined").forEach((element) => {
      const name = element.textContent.trim();
      if (!knownIcons.has(name)) return;

      const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
      svg.setAttribute("class", "app-icon");
      svg.setAttribute("viewBox", "0 0 24 24");
      svg.setAttribute("aria-hidden", "true");
      svg.setAttribute("focusable", "false");

      const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
      use.setAttribute("href", `${spriteUrl}#${name}`);
      svg.appendChild(use);
      element.replaceChildren(svg);
      element.setAttribute("aria-hidden", "true");
    });
  };

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", renderIcons, { once: true });
  } else {
    renderIcons();
  }
})();
