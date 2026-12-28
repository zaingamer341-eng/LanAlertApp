import asyncio
import json
import websockets

CLIENTS = set()

async def handler(websocket):
    CLIENTS.add(websocket)
    print(f"[+] Client connected: {websocket.remote_address}")
    try:
        async for _ in websocket:
            pass
    finally:
        CLIENTS.discard(websocket)
        print(f"[-] Client disconnected: {websocket.remote_address}")

async def console_sender():
    loop = asyncio.get_running_loop()
    while True:
        msg = await loop.run_in_executor(None, input, "Alert message (or 'quit'): ")
        msg = msg.strip()
        if msg.lower() == "quit":
            break
        if not CLIENTS:
            print("[!] Koi phone/client connected nahi hai.")
            continue
        payload = json.dumps({"message": msg or "LAN Alert!", "duration_sec": 7})
        await asyncio.gather(*(c.send(payload) for c in list(CLIENTS)), return_exceptions=True)
        print(f"[>] Sent to {len(CLIENTS)} client(s)")

async def main():
    async with websockets.serve(handler, "0.0.0.0", 8765):
        print("[*] WebSocket server listening on ws://0.0.0.0:8765")
        await console_sender()

if __name__ == "__main__":
    asyncio.run(main())
