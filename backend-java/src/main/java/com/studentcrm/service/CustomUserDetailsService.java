package com.studentcrm.service;

import com.studentcrm.model.Admin;
import com.studentcrm.model.Counselor;
import com.studentcrm.model.Trainer;
import com.studentcrm.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AdminService adminService;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private StudentService studentService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try admin
        try {
            return adminService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ignored) {
            // not an admin, continue
        }

        // Try counselor
        try {
            return counselorService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ignored) {
            // not a counselor, continue
        }

        // Try trainer
        Optional<Trainer> trainer = trainerService.getTrainerByUsername(username);
        if (trainer.isPresent()) {
            return new User(trainer.get().getUsername(), trainer.get().getPassword(),
                           new ArrayList<>());
        }

        // Try student
        Optional<Student> student = studentService.getStudentByUsername(username);
        if (student.isPresent()) {
            return new User(student.get().getUsername(), student.get().getPassword(),
                           new ArrayList<>());
        }

        throw new UsernameNotFoundException("User not found: " + username);
    }

    public String getUserRole(String username) {
        // Check if user is admin
        Optional<Admin> admin = adminService.findByUsername(username);
        if (admin.isPresent()) {
            return admin.get().getRole();
        }

        // Check if user is counselor
        Optional<Counselor> counselor = counselorService.getCounselorByUsername(username);
        if (counselor.isPresent()) {
            return counselor.get().getRole();
        }

        // Check if user is trainer
        Optional<Trainer> trainer = trainerService.getTrainerByUsername(username);
        if (trainer.isPresent()) {
            return trainer.get().getRole();
        }

        // Check if user is student
        Optional<Student> student = studentService.getStudentByUsername(username);
        if (student.isPresent()) {
            return "student";
        }

        return null;
    }

    public Object getUserByUsername(String username) {
        // Check if user is admin
        Optional<Admin> admin = adminService.findByUsername(username);
        if (admin.isPresent()) {
            return admin.get();
        }

        // Check if user is counselor
        Optional<Counselor> counselor = counselorService.getCounselorByUsername(username);
        if (counselor.isPresent()) {
            return counselor.get();
        }

        // Check if user is trainer
        Optional<Trainer> trainer = trainerService.getTrainerByUsername(username);
        if (trainer.isPresent()) {
            return trainer.get();
        }

        // Check if user is student
        Optional<Student> student = studentService.getStudentByUsername(username);
        if (student.isPresent()) {
            return student.get();
        }

        return null;
    }
}
