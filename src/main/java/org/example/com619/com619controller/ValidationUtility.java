package org.example.com619.com619controller;

public class ValidationUtility {

    private ValidationUtility() {
        /* This utility class should not be instantiated */
    }

    public static Boolean validateEmail(String email){
        return email != null && email.contains("@");
    }


    //Minimum of 8 Characters
    //Maximum of 25 characters
    //Containers Upper Case
    //Containers Lower Case
    // Containers a number
    public static Boolean validatePassword(String password){
        if (password == null) {
            return false;
        }

        return password.length() >= 8
                && password.length() <= 25
                && password.matches("[^A-Z]*[A-Z][\\s\\S]*")
                && password.matches("[^a-z]*[a-z][\\s\\S]*")
                && password.matches("\\D*\\d[\\s\\S]*");
    }
}
