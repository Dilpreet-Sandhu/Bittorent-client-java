package com.PeerCommunication;

import java.io.DataOutputStream;
import java.io.IOException;

public class Messages {

    public static void sendKeepAliveMessage(
        DataOutputStream out
    ) throws IOException {

        out.writeInt(0);

    }

    public static void sendChokeMessge(
        DataOutputStream out
    ) throws IOException {

        out.writeInt(1);

        out.writeByte(0);;

    }
    
    public static void sendUnChokeMessage(
        DataOutputStream out
    ) throws IOException {

        out.writeInt(1);

        out.writeByte(1);

    }

    public static void sendInterestedMessage(
        DataOutputStream out
    ) throws IOException {

        out.writeInt(1);

        out.writeByte(2);

    }

    public static void sendNotInterestedMessage(
        DataOutputStream out
    ) throws IOException {

        out.writeInt(1);

        out.writeByte(3);

    }
    
    public static void sendHaveMessage(
        DataOutputStream out,
        int index
    ) throws IOException{

        out.writeInt(5);

        out.writeByte(4);

        out.writeInt(index);

    }

    public static void sendBitFieldMessage(
        DataOutputStream out,
        byte[] bitField
    ) throws IOException {

        out.writeInt(1 + bitField.length);

        out.writeByte(5);

        out.write(bitField);

    }

    public static void requestPieceMessage(
        DataOutputStream out,
        int index,
        int offset,
        int length
    ) throws IOException{

        out.writeInt(13);

        out.writeByte(6);

        out.writeInt(index);
        out.writeInt(offset);
        out.writeInt(length);

    }

    public static void pieceMessage(
        DataOutputStream out,
        int length,
        int index,
        int begin,
        byte[] data
    ) throws IOException {

        out.writeInt(9 + length);

        out.writeByte(7);

        out.writeInt(index);

        out.writeInt(begin);

        out.write(data);

    }

     public static void cancelMessage(
        DataOutputStream out,
        int index,
        int offset,
        int length
    ) throws IOException{

        out.writeInt(13);

        out.writeByte(8);

        out.writeInt(index);
        out.writeInt(offset);
        out.writeInt(length);

    }
    
}
