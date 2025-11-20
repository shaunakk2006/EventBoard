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
/*
This file is acting as the Client File, reads messages from the keyboard and this sends and receives 
messages to the server and uses HTTP GET.
I used the TCPEchoClient, HttpURLConnection, and synchronization example files from moodle for this
link for the http get
 https://raw.githubusercontent.com/shaunakk2006/EventBoard/refs/heads/main/events.txt
when prompted to enter a message type import; with the link and it will show the events saved in events.txt
(I used the examples from the CA brief in the events.txt file)
*/
public class Client {
   private static final int PORT = 1234; //server port
    private static InetAddress host; //server host

    public static void main(String[] args) {
        //getting the localhost IP address
        try {
            host = InetAddress.getLocalHost();
        } catch (UnknownHostException e) {
            System.out.println("The host ID could not be found");
            System.exit(1); //exits if the host id couldnt be find
        }
        //starting up the client so it can communicate with the server
        runClient();
    }
    private static void runClient() {
        Socket link = null;

        try {
            //connect to the server at the specific host and port
            link = new Socket(host, PORT);
            //setting up the input and output streams for communicating with the server
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(link.getInputStream()));
            PrintWriter out = new PrintWriter(
                    link.getOutputStream(),
                    true
            );
            //reads the user input from their keyboard
            BufferedReader userEntry = new BufferedReader(
                    new InputStreamReader(System.in));

            String message;
            while (true) {
                System.out.print("Enter message: ");
                message = userEntry.readLine(); //reads user message

                //checks if user wants to import events.txt
                if (message.toLowerCase().startsWith("import;")) {
                    String[] parts = message.split(";", 2);
                    if (parts.length < 2) {
                        System.out.println("The import command didn't work, type import; followed by the URL");
                        continue; 
                    }
                    String urlLink = parts[1].trim(); //getting the url
                    importEvents(urlLink, out, in);   //calling the get method to import events
                    continue;          
                }
                //sends message to the server
                out.println(message);
                //reads and prints the server reply
                String response = in.readLine();
                System.out.println("Server replied: " + response);
                //stops server client communication if server sends TERMINATE
                if (response != null && response.equalsIgnoreCase("TERMINATE")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("I/O error: " + e.getMessage());
        } finally {
            try {
                if (link != null)
                    link.close(); //closing the url
            } catch (IOException e) {
                System.out.println("Unable to disconnect!");
            }
        }
    }
    //importing events.txt from the url, i used HTTPURLConnection example file for this
    private static void importEvents(String urlLink, PrintWriter out, BufferedReader in) {
        try {
            //creating the URL and opening the connection to it
            URL url = new URL(urlLink);
            URLConnection connection = url.openConnection();

            //displaying url information
            System.out.println("Protocol: " + url.getProtocol());
            System.out.println("Host: " + url.getHost());
            System.out.println("Default Port: " + url.getDefaultPort());
            System.out.println("Path: " + url.getPath());
            System.out.println("File: " + url.getFile());
            System.out.println();

            //reading events.txt
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            String line;
            int imported = 0; //counting imported events
            int skipped = 0;  //counting the amount of skipped invalid lines
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) //skips empty lines
                    continue; 

                String[] fields = line.split(";", 3); //expects 3 fields  date, time, description
                if (fields.length != 3) {
                    System.out.println("Skipping an invalid line: " + line);
                    skipped++;
                    continue; 
                }
                //making the add command to add events
                String addCommand = "add;" +
                        fields[0].trim() + ";" +
                        fields[1].trim() + ";" +
                        fields[2].trim();
                //sends the add command to the server and reads the server response
                out.println(addCommand);
                String response = in.readLine();
                System.out.println("Server replied: " + response);
                imported++;
            }
            //summarises what was imported and what was skipped
            System.out.println("\nImported: " + imported + "; Skipped: " + skipped);
        } 
        catch (IOException e) {
            System.out.println("I/O error during import: " + e.getMessage());
        }
    }
}