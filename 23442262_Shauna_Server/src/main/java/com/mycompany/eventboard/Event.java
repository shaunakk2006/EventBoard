/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.eventboard;

/**
 *
 * @author shaun
 */
//creates the event object with date,time and description and converts them to string so that the client and server can easily get them
public class Event {
    String date;
    String time;
    String description;

    public Event(String date, String time, String description) {
        this.date = date;
        this.time = time;
        this.description = description;
    }

    // Format as string for server reply
    public String toString() {
        return time + ", " + description;
    }
}
