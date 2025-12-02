package com.edube.backend.util;

import com.edube.backend.model.User;

public class RoleGetter {

    public static String getRoleFromUser(User user) {
        if (user.getMentor() != null) {
            return "MENTOR";
        } else if (user.getLearner() != null) {
            return "LEARNER";
        } else if (user.getAdmin() != null) {
            return "ADMIN";
        }else {
            return "USER";
        }
    }
}
