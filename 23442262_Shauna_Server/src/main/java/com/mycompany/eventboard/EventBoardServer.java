/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.eventboard;

/**
 *
 * @author shaun
 */
import java.io.*;
import java.net.*;
import java.util.*;
//accepts multiple client connections and starts a thread for each connection
//i used the TCPEchoServerThreads and synchronization example files from moodle to create this file
public class EventBoardServer {

    private static ServerSocket servSock;
    private static final int PORT = 1234; //server port
    private static List<String> events = new ArrayList<>(); //shared event list

    public static void main(String[] args) {
        System.out.println("Opening port");
        try {
            servSock = new ServerSocket(PORT); //opening the server port
        } catch (IOException e) {
            System.out.println("Unable to connect to port");
            System.exit(1);
        }
        //looping so that it will continuously accept clients
        do {
            run();
        } while (true);
    } 

    private static void run() {
        Socket link = null;
        try {
            link = servSock.accept(); //waiting for the client
            String clientID = ("Client " + link.getPort()); //using the port as an ID
            //starting a new thread for each client
            Runnable resource = new EventBoard(link, clientID, events);
            Thread t = new Thread(resource);
            t.start();

        } catch (IOException e1) {
            e1.printStackTrace();
            try {
                if (link != null) link.close();
            } catch (IOException e2) {
                System.out.println("Unable to disconnect!");
                System.exit(1);
            }
        }
    }
}