const basket = 'solana,bonk,jupiter-exchange-solana,seeker,usd-coin,tether'
module.exports = async function market(req, res) {
  if (req.method !== 'GET') return res.status(405).end()
  const { kind, ids } = req.query
  const pro = process.env.COINGECKO_PRO_API_KEY
  const demo = process.env.COINGECKO_DEMO_API_KEY
  const origin = pro ? 'https://pro-api.coingecko.com/api/v3' : 'https://api.coingecko.com/api/v3'
  let url
  let headers = { Accept: 'application/json' }
  if (pro) headers['x-cg-pro-api-key'] = pro
  else if (demo) headers['x-cg-demo-api-key'] = demo
  if (kind === 'markets') {
    url = origin + '/coins/markets?vs_currency=usd&ids=' + basket + '&sparkline=true'
  } else if (kind === 'tokens' && typeof ids === 'string' && ids.length <= 1124 &&
             ids.split(',').length <= 25 && ids.split(',').every(x => /^[1-9A-HJ-NP-Za-km-z]{32,44}$/.test(x))) {
    const base = pro || demo ? origin + '/onchain' : 'https://api.geckoterminal.com/api/v2'
    url = base + '/networks/solana/tokens/multi/' + ids + '?include=top_pools'
  } else return res.status(400).json({ error: 'Unknown request' })
  try {
    const r = await fetch(url, { headers, signal: AbortSignal.timeout(9000), redirect: 'error' })
    if (!r.ok) return res.status(r.status === 429 ? 429 : 502).json({ error: 'Market unavailable', status: r.status })
    const data = await r.json()
    if (!Array.isArray(kind === 'markets' ? data : data.data)) throw Error()
    res.setHeader('Cache-Control', 'public, max-age=30, s-maxage=90, stale-while-revalidate=120')
    return res.status(200).json(data)
  } catch { return res.status(502).json({ error: 'Market unavailable' }) }
}
