"""Measures the live cost of one anchor on each candidate (SPIKE-002, throwaway code).

Uses only free read calls: eth_gasPrice, eth_estimateGas and eth_call. Nothing is sent.
Writes costs.json and prints a table in Rand.
"""

import json
import os
import urllib.request
from datetime import datetime, timezone

from Crypto.Hash import keccak

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = json.load(open(os.path.join(HERE, "anchor-0001.json")))["root"]
SENDER = "0x" + "11" * 20  # any address works for estimation
BASE_GAS_ORACLE = "0x420000000000000000000000000000000000000F"
BTC_ANCHOR_VBYTES = 153  # 1 P2WPKH input, 1 change output, 1 OP_RETURN with 32 bytes
ANCHORS_PER_YEAR = {"hourly (worst case, LED-002)": 8760, "daily (minimum, LED-002)": 365}


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "acb-spike"})
    return json.load(urllib.request.urlopen(req, timeout=20))


def rpc(url, method, params):
    body = json.dumps({"jsonrpc": "2.0", "id": 1, "method": method, "params": params}).encode()
    req = urllib.request.Request(url, body, {"Content-Type": "application/json", "User-Agent": "acb-spike"})
    reply = json.load(urllib.request.urlopen(req, timeout=20))
    if "error" in reply:
        raise RuntimeError(f"{url} {method}: {reply['error']}")
    return reply["result"]


def selector(signature):
    return keccak.new(digest_bits=256, data=signature.encode()).hexdigest()[:8]


def rlp(item):
    if isinstance(item, int):
        item = item.to_bytes((item.bit_length() + 7) // 8, "big") if item else b""
    if isinstance(item, bytes):
        if len(item) == 1 and item[0] < 0x80:
            return item
        return _len(len(item), 0x80) + item
    payload = b"".join(rlp(x) for x in item)
    return _len(len(payload), 0xC0) + payload


def _len(n, offset):
    if n < 56:
        return bytes([offset + n])
    b = n.to_bytes((n.bit_length() + 7) // 8, "big")
    return bytes([offset + 55 + len(b)]) + b


def evm_anchor_cost(url, chain_id, l1_oracle=False):
    data = "0x" + ROOT
    gas_price = int(rpc(url, "eth_gasPrice", []), 16)
    gas = int(rpc(url, "eth_estimateGas", [{"from": SENDER, "to": SENDER, "data": data}]), 16)
    fee = gas * gas_price
    l1_fee = 0
    if l1_oracle:
        unsigned = b"\x02" + rlp([chain_id, 0, gas_price, gas_price, gas, bytes.fromhex(SENDER[2:]), 0,
                                  bytes.fromhex(ROOT), []])
        arg = unsigned.hex()
        padded = arg + "0" * ((64 - len(arg) % 64) % 64)
        call = "0x" + selector("getL1Fee(bytes)") + f"{32:064x}" + f"{len(unsigned):064x}" + padded
        l1_fee = int(rpc(url, "eth_call", [{"to": BASE_GAS_ORACLE, "data": call}, "latest"]), 16)
    return {"gas": gas, "gas_price_wei": gas_price, "execution_fee_wei": fee, "l1_data_fee_wei": l1_fee,
            "total_native": (fee + l1_fee) / 1e18}


def main():
    prices = get("https://api.coingecko.com/api/v3/simple/price"
                 "?ids=bitcoin,ethereum,polygon-ecosystem-token&vs_currencies=zar")
    zar = {"BTC": prices["bitcoin"]["zar"], "ETH": prices["ethereum"]["zar"],
           "POL": prices["polygon-ecosystem-token"]["zar"]}

    results = {}
    base = evm_anchor_cost("https://mainnet.base.org", 8453, l1_oracle=True)
    results["Base"] = {**base, "native": "ETH", "zar_per_anchor": base["total_native"] * zar["ETH"]}
    polygon = evm_anchor_cost("https://polygon-bor-rpc.publicnode.com", 137)
    results["Polygon PoS"] = {**polygon, "native": "POL", "zar_per_anchor": polygon["total_native"] * zar["POL"]}
    sat_per_vb = get("https://blockstream.info/api/fee-estimates")["6"]
    btc = sat_per_vb * BTC_ANCHOR_VBYTES / 1e8
    results["Bitcoin, own transaction"] = {"sat_per_vbyte_6_blocks": sat_per_vb, "vbytes": BTC_ANCHOR_VBYTES,
                                           "total_native": btc, "native": "BTC", "zar_per_anchor": btc * zar["BTC"]}
    results["Bitcoin via OpenTimestamps"] = {"total_native": 0, "native": "BTC", "zar_per_anchor": 0.0,
                                             "note": "Calendar servers pay; free to the user"}

    for r in results.values():
        r["zar_per_year"] = {k: r["zar_per_anchor"] * n for k, n in ANCHORS_PER_YEAR.items()}

    out = {"measured_at": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"), "zar_prices": zar,
           "results": results}
    with open(os.path.join(HERE, "costs.json"), "w") as f:
        json.dump(out, f, indent=2)
        f.write("\n")

    print(f"Measured {out['measured_at']}  prices in ZAR: {zar}")
    print(f"{'Candidate':30} {'R per anchor':>14} {'R/yr hourly':>14} {'R/yr daily':>12}")
    for name, r in results.items():
        y = list(r["zar_per_year"].values())
        print(f"{name:30} {r['zar_per_anchor']:14.4f} {y[0]:14.2f} {y[1]:12.2f}")


if __name__ == "__main__":
    main()
