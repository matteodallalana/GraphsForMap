package src.UDPdemo;

import java.io.IOException;
import java.net.*;

public class UDPThread extends Thread{
    private DatagramSocket socket;
    private boolean running;
    private byte[] buf = new byte[256];

    public UDPThread() throws SocketException {
        socket = new DatagramSocket(6500);
    }

    public void run(){
        running = true;

        while (running){
            try{
            //ricevo un datagramma
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);

                InetAddress address = packet.getAddress();
                int port = packet.getPort();

                String received = new String(buf, 0, buf.length);
                System.out.println("SERVER: " + received);

                if(received.equals("close")){
                    running = false;
                }

        }catch(IOException ioe) {
                running = false;
            }
        }
    }
}
