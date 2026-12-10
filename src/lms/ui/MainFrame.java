package lms.ui;

import lms.model.*;
import lms.service.Library;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final Library library;

    public MainFrame(Library library) {
        super("Library Management System");
        this.library = library;

        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);
    }
}