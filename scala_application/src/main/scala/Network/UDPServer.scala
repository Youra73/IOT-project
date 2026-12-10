package Network

import java.net.{DatagramSocket, DatagramPacket, SocketException}
import java.nio.charset.StandardCharsets

class UDPServer(port: Int, onMessage: String => Unit) {

  private val socket = new DatagramSocket(port)

  private val receiverThread = new Thread(() => {
    println(s"UDP server listening on port $port")

    val buffer = new Array[Byte](1024)

    while (!socket.isClosed) {
      try {
        val packet = new DatagramPacket(buffer, buffer.length)
        socket.receive(packet)

        val message = new String(
          packet.getData,
          packet.getOffset,
          packet.getLength,
          StandardCharsets.UTF_8
        )

        onMessage(message)

      } catch {
        case _: SocketException if socket.isClosed =>
          // Arrêt normal du serveur
      }
    }
  })

  receiverThread.setName("UDP-Receiver")

  def start(): Unit = {
    receiverThread.start()
  }

  def stop(): Unit = {
    socket.close()
    receiverThread.join()
    println("UDP server stopped")
  }
}
