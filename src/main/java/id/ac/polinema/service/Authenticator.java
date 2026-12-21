package id.ac.polinema.service;

import id.ac.polinema.model.User;

/** INTERFACE autentikasi yang dipakai LoginFrame (Dependency Inversion). */
public interface Authenticator {

    /** @return User bila username dan password cocok, selain itu null */
    User authenticate(String username, char[] password);

    /** OVERLOADING: sekaligus mencocokkan peran yang dipilih di layar login. */
    User authenticate(String username, char[] password, User.Role role);
}
