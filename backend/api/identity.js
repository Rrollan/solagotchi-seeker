const links = require('../assetlinks.json')
module.exports = function identity(req,res) {
  // Android's Solana verifier matches the exact MIME type, without a charset.
  res.setHeader('Content-Type','application/json')
  res.end(Buffer.from(JSON.stringify(links)))
}
