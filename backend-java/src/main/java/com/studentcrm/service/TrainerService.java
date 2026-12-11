package com.studentcrm.service;

import com.studentcrm.model.Trainer;
import com.studentcrm.model.Student;
import com.studentcrm.repository.TrainerRepository;
import com.studentcrm.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TrainerService {

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAll();
    }

    public Optional<Trainer> getTrainerById(Long id) {
        return trainerRepository.findById(id);
    }

    public Optional<Trainer> getTrainerByUsername(String username) {
        return trainerRepository.findByUsername(username);
    }

    public Optional<Trainer> getTrainerByEmail(String email) {
        return trainerRepository.findByEmail(email);
    }

    public Trainer addTrainer(Trainer trainer) {
        trainer.setPassword(passwordEncoder.encode(trainer.getPassword()));
        trainer.setCreatedDate(LocalDateTime.now());
        trainer.setUpdatedDate(LocalDateTime.now());
        return trainerRepository.save(trainer);
    }

    public Trainer updateTrainer(Long id, Trainer trainerDetails) {
        Optional<Trainer> optionalTrainer = trainerRepository.findById(id);
        if (optionalTrainer.isPresent()) {
            Trainer trainer = optionalTrainer.get();
            trainer.setName(trainerDetails.getName());
            trainer.setEmail(trainerDetails.getEmail());
            trainer.setPhone(trainerDetails.getPhone());
            trainer.setStatus(trainerDetails.getStatus());
            trainer.setUpdatedDate(LocalDateTime.now());
            return trainerRepository.save(trainer);
        }
        return null;
    }

    public boolean deleteTrainer(Long id) {
        if (trainerRepository.existsById(id)) {
            // Unassign students from this trainer
            List<Student> assignedStudents = studentRepository.findByTrainer_TrainerId(id);
            for (Student student : assignedStudents) {
                student.setTrainer(null);
                studentRepository.save(student);
            }
            trainerRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public void updateAssignedStudentsCount(Long trainerId) {
        Optional<Trainer> trainer = trainerRepository.findById(trainerId);
        if (trainer.isPresent()) {
            long count = studentRepository.findByTrainer_TrainerId(trainerId).size();
            trainer.get().setAssignedStudentsCount((int) count);
            trainerRepository.save(trainer.get());
        }
    }

    public List<Student> getTrainerStudents(Long trainerId) {
        return studentRepository.findByTrainer_TrainerId(trainerId);
    }

    public String getRoleByUsername(String username) {
        Optional<Trainer> trainer = trainerRepository.findByUsername(username);
        return trainer.map(Trainer::getRole).orElse(null);
    }
}
