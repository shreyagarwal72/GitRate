(async function () {
  const parts = location.pathname.split("/").filter(Boolean);
  if (parts.length < 2) return;
  const repo = `${parts[0]}/${parts[1]}`;
  const actions = document.querySelector(".pagehead-actions");
  if (!actions || document.getElementById("gitrate-ext-pill")) return;

  let label = "★ Rate on GitRate";
  try {
    const res = await fetch(`https://raw.githubusercontent.com/shreyagarwal72/foss-reviews-db/main/reviews/${repo}.json`);
    if (res.ok) {
      const data = await res.json();
      label = `★ ${data.averageRating}/5 (${data.reviewCount})`;
    }
  } catch {}

  const li = document.createElement("li");
  const a = document.createElement("a");
  a.id = "gitrate-ext-pill";
  a.href = `https://gitrate.pages.dev/repo.html?r=${encodeURIComponent(repo)}`;
  a.target = "_blank";
  a.textContent = label;
  a.style.cssText =
    "display:inline-flex;align-items:center;padding:3px 10px;font-size:12px;font-weight:600;border-radius:6px;background:#0A0B0D;color:#D4FF3A;border:1px solid #D4FF3A;text-decoration:none;margin-left:6px;";
  li.appendChild(a);
  actions.prepend(li);
})();
