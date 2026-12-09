package com.beautysalon.client;

import com.beautysalon.client.api.ApiClient;
import com.beautysalon.client.ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ApiClient apiClient = new ApiClient();

            LoginFrame loginFrame = new LoginFrame(apiClient);
            loginFrame.setVisible(true);

        });
    }
}