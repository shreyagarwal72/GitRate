export async function onRequest(context) {
  const url = new URL(context.request.url);
  const headers = {
    "User-Agent": "GitRate-Pages",
    Accept: "application/vnd.github+json",
  };
  if (context.env.GITHUB_TOKEN) {
    headers.Authorization = `Bearer ${context.env.GITHUB_TOKEN}`;
  }

  const res = await fetch(`https://api.github.com${url.pathname}`, {
    headers,
    cf: { cacheTtl: 900, cacheEverything: true },
  });

  return new Response(await res.text(), {
    status: res.status,
    headers: {
      "Content-Type": "application/json",
      "Access-Control-Allow-Origin": "*",
      "Cache-Control": "public, max-age=900",
    },
  });
}
