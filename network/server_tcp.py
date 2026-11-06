from socket import socket, AF_INET, SOCK_STREAM
from argparse import ArgumentParser
# define command line interface
parser = ArgumentParser()
parser.add_argument('-ip', help='IP')
parser.add_argument('-server_port', type=int, help='Server port')
# parse command line options
args = parser.parse_args()
# create a TCP socket
with socket(AF_INET, SOCK_STREAM) as server_socket:
    # bind server with a specific network address
    # which consists of IP and port number
    server_socket.bind((args.ip, args.server_port))
    # start listening for requests
    server_socket.listen()
    print(f'TCP server up and listening on {args.ip}:{args.server_port}')
    # accept an incoming connection
    client_socket, client_address = server_socket.accept()
    print(f'Connection established with {client_address[0]}:{client_address[1]}')
    while True:
        # receive data from the client
        data: bytes = client_socket.recv(1024)
        print(f'Received message: {data.decode()}')
        # send response to client
        client_socket.send('Message received'.encode())

""" Pour lancer le serveur :
    - ouvrir 2 terminaux et cd dans network
    - dans le premier terminal, lancer : python server_tcp.py -ip 127.0.0.1 -server_port 5000 
    - dans le second, lancer la simulation : python sensor_sim.py --proto tcp --port 5000"""      