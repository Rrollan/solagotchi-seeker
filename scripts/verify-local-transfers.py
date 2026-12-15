from solders.litesvm import LiteSVM
from solders.transaction import Transaction
from solders.token.associated import get_associated_token_address as ata
from solders.token.state import TokenAccount,Mint,TokenAccountState
from solders.account import Account
from solders.pubkey import Pubkey
from solders.transaction_metadata import FailedTransactionMetadata
from base64 import b64decode
import re
mint=Pubkey.from_string('EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v')
token=Pubkey.from_string('TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA')
def seed(s,payer):
    s.airdrop(payer,2_000_000_000)
    s.set_account(mint,Account(s.minimum_balance_for_rent_exemption(82),bytes(Mint(None,100000000,6,True)),token))
    s.set_account(ata(payer,mint),Account(s.minimum_balance_for_rent_exemption(165),bytes(TokenAccount(mint,payer,100000000,None,TokenAccountState.Initialized,None,0)),token))
def check(fixture):
    s=LiteSVM()
    dest=Pubkey.from_string('J2xccRtuG43drESLYznHhLhQkLTdfepcKYbiQ9BsJVaf')
    text=open(f'app/build/test-results/testDebugUnitTest/TEST-com.solagotchi.{fixture}.xml').read()
    txs=re.findall(r'LOCAL_LEDGER_\d=([a-zA-Z0-9+/=]+)',text)
    assert len(txs)==3
    payer=Transaction.from_bytes(b64decode(txs[0])).message.account_keys[0]
    seed(s,payer)
    print(fixture)
    for i,t in enumerate(txs):
        tx=Transaction.from_bytes(b64decode(t));tx.verify()
        r=s.send_transaction(tx)
        assert not isinstance(r,FailedTransactionMetadata),str(r)[:1300]
        print(['SOL','USDC + create ATA','USDC existing ATA'][i], 'OK',r.compute_units_consumed(),'CU')
    assert s.get_balance(dest)==2321456
    assert TokenAccount.from_bytes(s.get_account(ata(dest,mint)).data).amount==2*2321456
    assert TokenAccount.from_bytes(s.get_account(ata(payer,mint)).data).amount==100000000-2*2321456
    assert s.get_balance(payer)==2000000000-2321456-15000-s.minimum_balance_for_rent_exemption(165)
    assert isinstance(s.send_transaction(tx),FailedTransactionMetadata)
    print('Balances, rent, 3 fees, signatures and replay protection OK.')

if __name__=='__main__':
    check('PayWireTest')
    check('PocketTest')
