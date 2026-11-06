"""Simule un Arduino avec 2 capteurs : température et pouls (heartbeat).

Exemples :
    python sensor_sim.py --proto udp
    python sensor_sim.py --proto tcp --port 5000 --interval-temp 2 --interval-hr 0.5
"""
import argparse
import json
import random
import socket
import time


class Capteur:
    """Un capteur simulé : sa valeur dérive doucement (marche aléatoire)."""

    def __init__(self, nom, unite, depart, vmin, vmax, pas, intervalle, entier=False):
        self.nom = nom
        self.unite = unite
        self.valeur = depart
        self.vmin, self.vmax = vmin, vmax
        self.pas = pas
        self.intervalle = intervalle   # secondes entre 2 mesures
        self.entier = entier

    def mesurer(self):
        self.valeur += random.uniform(-self.pas, self.pas)
        self.valeur = max(self.vmin, min(self.vmax, self.valeur))
        return round(self.valeur) if self.entier else round(self.valeur, 2)


class CapteurPouls(Capteur):
    """Pouls : comme les autres, mais avec de petits pics de stress aléatoires."""

    def mesurer(self):
        if random.random() < 0.03:                 # ~3 % de chance de pic de stress
            self.valeur += random.uniform(15, 35)
        else:                                      # sinon retour progressif vers le calme
            self.valeur += (75 - self.valeur) * 0.05
        return super().mesurer()


def construire_message(nom, seq, valeur, unite):
    # Couche applicative : même format JSON que précédemment, terminé par '\n'
    msg = {
        "sensor": nom,
        "seq": seq,        # numéro commun à tous les messages (détection des pertes)
        "value": valeur,
        "unit": unite,
        "ts": time.time(),
    }
    return (json.dumps(msg) + "\n").encode("utf-8")


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--proto", choices=["tcp", "udp"], default="udp")
    p.add_argument("--host", default="127.0.0.1")
    p.add_argument("--port", type=int, default=5000)
    p.add_argument("--interval-temp", type=float, default=1.0,
                   help="secondes entre 2 mesures de température")
    p.add_argument("--interval-hr", type=float, default=0.5,
                   help="secondes entre 2 mesures de pouls")
    p.add_argument("--loss", type=float, default=0.0,
                   help="UDP uniquement : probabilité (0-1) de perdre volontairement un paquet")
    args = p.parse_args()

    capteurs = [
        Capteur("temperature", "C", 22.0, 10.0, 35.0, 0.3, args.interval_temp),
        CapteurPouls("heartbeat", "bpm", 75, 50, 180, 2, args.interval_hr, entier=True),
    ]

    if args.proto == "tcp":
        sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        sock.connect((args.host, args.port))  # handshake TCP
    else:
        sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

    print(f"Envoi en {args.proto.upper()} vers {args.host}:{args.port} (Ctrl+C pour arrêter)")

    seq = 0
    prochain = {c.nom: time.time() for c in capteurs}  # heure du prochain envoi de chaque capteur
    try:
        while True:
            maintenant = time.time()
            for c in capteurs:
                if maintenant < prochain[c.nom]:
                    continue
                valeur = c.mesurer()
                data = construire_message(c.nom, seq, valeur, c.unite)

                if args.proto == "tcp":
                    sock.sendall(data)
                    print(f"-> seq={seq} {c.nom} = {valeur} {c.unite}")
                elif random.random() >= args.loss:
                    sock.sendto(data, (args.host, args.port))
                    print(f"-> seq={seq} {c.nom} = {valeur} {c.unite}")
                else:
                    print(f"   (paquet {seq} {c.nom} volontairement perdu)")

                seq += 1
                prochain[c.nom] = maintenant + c.intervalle
            time.sleep(0.01)
    except KeyboardInterrupt:
        pass
    finally:
        sock.close()


if __name__ == "__main__":
    main()