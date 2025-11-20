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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

//i used the TCPEchoServer and TCPEchoClientand the synchronizatione example files from moodle to create this file
//This file handles each client connection. This is the client managing the server commands
//The client handler file
public class EventBoard implements Runnable {
    Socket client_link; //socket used for communication with the server
    String clientID;  
    List<String> events; //the list of events stored on the server
    //creates the client with a socket, id and the events list
    public EventBoard(Socket connection, String cID, List<String> sharedEvents) {
        client_link = connection;
        clientID = cID;
        events = sharedEvents;
    }
    //this is the main method that handles communication with the server
    public void run() {
        try {
            //the streams for reading from and writing to the server
            BufferedReader in = new BufferedReader(new InputStreamReader(client_link.getInputStream()));
            PrintWriter out = new PrintWriter(client_link.getOutputStream(), true);
            String message;
            //waiting for messages from the client until the server or user stops everything
            while ((message = in.readLine()) != null) {
                //if the client sends stop the server will terminate and close the connection between the two
                if (message.equalsIgnoreCase("STOP")) {
                    out.println("TERMINATE");
                }
                //splits the client message into 4 fields: action; date; time; description
                String[] parts = message.split(";", 4);
                if (parts.length < 4) {
                    //if the message does not have all required fields, send an error
                    //it is only out.println because if I used system.out.println it wouldnt send to the server only to the user
                    out.println("InvalidCommandException: must have 4 fields");
                    continue; 
                }
                String action = parts[0];  
                String date = parts[1];
                String time = parts[2];
                String desc = parts[3];
                //performs the action that the user wants
                String reply = handleAction(action, date, time, desc);
                out.println(reply); //sends response back
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            //makes sure the socket is closed when its finished
            try {
                System.out.println("Closing connection with " + clientID);
                client_link.close();
            } catch (IOException e) {
                System.out.println("Unable to disconnect");
            }
        }
    }
    //handles actions add, remove, or list; synchronized to prevent data being manipulated at the same time causing issues
    private synchronized String handleAction(String action, String date, String time, String desc) {
        switch (action.toLowerCase()) {
            case ("add"):
                //add event to the shared list
                events.add(date + "; " + time + ", " + desc);
                return listEventsForDate(date); //return all events for that particular date
            case ("remove"):
                //remove the event and if it doesn't exist send error
                boolean removed = events.remove(date + "; " + time + ", " + desc);
                if (!removed) 
                    return ("InvalidCommandException: event does not exist");
                return listEventsForDate(date);
            case ("list"):
                //returns all events for a specific date
                return listEventsForDate(date);
            default:
                //if an unknown command was used
                return ("InvalidCommandException: action must be add/remove/list");
        }
    }
    
    //lists all events for a specific date and is sorted by time
    private String listEventsForDate(String date) {
        List<String> eventsForDate = new ArrayList<>();
        //getting all events that match the same date
        for (String e : events) {
            if (e.startsWith(date + ";")) {
                //removes date but keeps time and description
                eventsForDate.add(e.substring(e.indexOf(";") + 2));
            }
        }
        if (eventsForDate.isEmpty()) 
            return ("no events"); //return no events if no events were found
        //sorts events using local time
        eventsForDate.sort((e1, e2) -> {
            try {
                //getting times from the different event strings
                String time1Str = e1.split(",")[0].trim();
                String time2Str = e2.split(",")[0].trim();
                LocalTime t1 = parseTime(time1Str);
                LocalTime t2 = parseTime(time2Str);
                return t1.compareTo(t2); //comparing the time
            } catch (Exception ex) {
                return 0; //keeps the original order of everything if comparison doesnt work
            }
        });

        //prints all events for that date when displaying
        return String.join("; ", eventsForDate);
    }
    //helps change times like 4pm or 3:30pm into the localtime
    private LocalTime parseTime(String timeStr) throws DateTimeParseException {
        //changes the string to uppercase and replaces a . with : for the time
        timeStr = timeStr.toUpperCase().replace(".", ":").trim();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
        if (!timeStr.contains(":")) {
            //handles hours like 3PM to 3:00PM
            timeStr = timeStr.replace(" PM", ":00 PM").replace(" AM", ":00 AM");
        }
        return LocalTime.parse(timeStr, formatter); //returns the time as the LocalTime
    }
}

