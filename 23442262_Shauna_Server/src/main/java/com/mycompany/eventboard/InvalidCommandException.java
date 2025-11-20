/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.eventboard;

/**
 *
 * @author shaun
 */
public class InvalidCommandException extends Exception {
    //custom exception class file
    public InvalidCommandException(String message) {
        super(message);  
    }

}
/*invalidcommandexception class is used to create a custom error to send to the user when they do something wrong
    it gets the (message) to send from code that gets the error like:
             case "remove":
                //remove the event and if it doesn't exist send error
                boolean removed = events.remove(date + "; " + time + ", " + desc);
                if (!removed) return "InvalidCommandException: event does not exist";
    and the message tells the user what went wrong with their code
*/

