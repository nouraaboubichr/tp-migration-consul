"""Validation réelle de l'inscription, des checks, du routage et des données."""
import json, time, urllib.request
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
base = "http://127.0.0.1:8500"
gateway = "http://127.0.0.1:8888"
services = ("SERVICE-CLIENT","SERVICE-VOITURE","SERVICE-GATEWAY")
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
def get(url):
    with opener.open(url, timeout=8) as r:
        assert r.status == 200, r.status
        return json.load(r)
def run():
    catalog = get(base + "/v1/catalog/services")
    assert all(s in catalog for s in services), catalog
    health = {}
    for service in services:
        instances = get(base+"/v1/health/service/"+service+"?passing=true")
        assert instances, service
        health[service] = [{"id":x["Service"]["ID"], "address":x["Service"]["Address"], "port":x["Service"]["Port"], "checks":[{"name":c["Name"],"status":c["Status"]} for c in x["Checks"]]} for x in instances]
        assert all(c["status"]=="passing" for x in health[service] for c in x["checks"])
    clients = get(gateway+"/SERVICE-CLIENT/api/client")
    assert len(clients)>=3 and clients[0]["nom"]
    cars = get(gateway+"/SERVICE-VOITURE/api/car")
    assert len(cars)>=3 and all(c["client"] and c["client"]["nom"] for c in cars[:3]),cars
    car = get(gateway+"/SERVICE-VOITURE/api/car/"+str(cars[0]["id"]))
    assert car["client"]["id"]==cars[0]["client"]["id"]
    routes = get(gateway+"/actuator/gateway/routes")
    for s in services[:2]:
        assert any(route.get("uri")=="lb://"+s for route in routes),routes
    return dict(test="PASS",catalog=catalog,health=health,clients=clients,voitures=cars,voiture_par_id=car,routes=routes)
if __name__=="__main__":
    for i in range(45):
        try:
            data=run()
            (ROOT/"resultats").mkdir(exist_ok=True)
            (ROOT/"resultats"/"tests-consul.json").write_text(json.dumps(data,ensure_ascii=False,indent=2))
            print("PASS : services Consul, checks passing, Gateway et jointure HTTP",flush=True)
            break
        except Exception as e:
            print("Attente:",repr(e),flush=True)
            if i==44: raise
            time.sleep(2)
