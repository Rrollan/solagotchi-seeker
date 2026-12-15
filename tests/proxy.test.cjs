const {test, beforeEach, afterEach} = require('node:test')
const assert = require('node:assert/strict')
const handler = require('../backend/api/market')
const identity = require('../backend/api/identity')
const mint = 'SKRbvo6Gf7GondiT3BbTfuRDPqLWei4j2Qy2NPGZhW3'
const original = global.fetch
const env = ['COINGECKO_DEMO_API_KEY','COINGECKO_PRO_API_KEY']
const saved = env.map(k => process.env[k])
let calls
function response() {
  return {
    headers: {}, code: 200,
    setHeader(name, value) { this.headers[name] = value },
    status(code) { this.code = code; return this },
    end(data) { this.body = data; return this },
    json(data) { this.body = data; return this }
  }
}
async function run(query, method = 'GET') {
  const res = response()
  await handler({query, method}, res)
  return res
}
beforeEach(() => {
  for (const k of env) delete process.env[k]
  calls = []
  global.fetch = async (url, options) => {
    calls.push({url:new URL(url), options})
    return { ok:true, json:async () => url.includes('/coins/markets') ? [] : {data:[]} }
  }
})
afterEach(() => {
  global.fetch = original
  env.forEach((k,i) => { if (saved[i] === undefined) delete process.env[k]; else process.env[k] = saved[i] })
})
test('Six USD markets with sparklines and edge caching work without a key',async () => {
  const res = await run({kind:'markets'})
  assert.equal(res.code,200)
  const {url,options} = calls[0]
  assert.equal(url.origin + url.pathname,'https://api.coingecko.com/api/v3/coins/markets')
  assert.equal(url.searchParams.get('ids'),'solana,bonk,jupiter-exchange-solana,seeker,usd-coin,tether')
  assert.equal(url.searchParams.get('vs_currency'),'usd')
  assert.equal(url.searchParams.get('sparkline'),'true')
  assert.deepEqual(Object.keys(options.headers),['Accept'])
  assert.equal(options.redirect,'error')
  assert.match(res.headers['Cache-Control'],/s-maxage=90/)
})
test('Mint batches stay on GeckoTerminal without a key',async () => {
  const ids = Array(25).fill(mint).join(',')
  assert.equal((await run({kind:'tokens',ids})).code,200)
  assert.equal(calls[0].url.origin,'https://api.geckoterminal.com')
  assert.equal(calls[0].url.searchParams.get('include'),'top_pools')
})
for(const [i,tier,host] of [[0,'demo','api.coingecko.com'],[1,'pro','pro-api.coingecko.com']]){
  test(tier + ' credentials stay in upstream headers',async () => {
    const marker = 'dummy-' + process.pid
    process.env[env[i]] = marker
    for(const query of [{kind:'markets'},{kind:'tokens',ids:mint}]){
      const res = await run(query)
      const {url,options} = calls.at(-1)
      assert.equal(url.hostname,host)
      assert.equal(options.headers['x-cg-'+tier+'-api-key'],marker)
      assert.equal(url.href.includes(marker),false)
      assert.equal(JSON.stringify(res).includes(marker),false)
    }
  })
}
test('Bad mints, large batches and writes never reach the upstream',async () => {
  for(const ids of [null,'',mint + ',','../markets',mint+'?a=b','0'.repeat(44),Array(26).fill(mint).join(',')]){
    assert.equal((await run({kind:'tokens',ids})).code,400)
  }
  assert.equal((await run({kind:'markets'},'POST')).code,405)
  assert.equal(calls.length,0)
})
test('Quota, unavailable markets and malformed results cannot create prices',async () => {
  for(const status of [429,503]){
    global.fetch = async () => ({ok:false,status})
    const res = await run({kind:'markets'})
    assert.equal(res.code,status===429 ? 429 : 502)
    assert.equal(Array.isArray(res.body),false)
  }
  global.fetch = async () => ({ok:true,json:async()=>({})})
  assert.equal((await run({kind:'markets'})).code,502)
  global.fetch = async () => {throw new Error('timeout')}
  assert.equal((await run({kind:'markets'})).code,502)
})
test('The Android identity endpoint uses the expected JSON content type and package',() => {
  const res = response()
  identity({},res)
  assert.equal(res.headers['Content-Type'],'application/json')
  assert.equal(JSON.parse(res.body.toString())[0].target.package_name,'com.solagotchi')
})
