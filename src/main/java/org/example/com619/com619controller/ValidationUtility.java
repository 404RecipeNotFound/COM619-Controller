package org.example.com619.com619controller;

public class ValidationUtility {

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
                && password.matches(".*[A-Z].*")
                && password.matches(".*[a-z].*")
                && password.matches(".*[0-9].*");
    }

    public  Boolean validatePassword2(String password){
        if (password == null) {
            return false;
        }

        return password.length() >= 8
                && password.length() <= 25
                && password.matches(".*[A-Z].*")
                && password.matches(".*[a-z].*")
                && password.matches(".*[0-9].*");
    }
}
