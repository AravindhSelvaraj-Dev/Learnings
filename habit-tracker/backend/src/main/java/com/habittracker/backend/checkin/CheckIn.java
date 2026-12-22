package com.habittracker.backend.checkin;

import com.habittracker.backend.habit.Habit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "check_ins", uniqueConstraints = @UniqueConstraint(columnNames = {"habit_id", "date"}))
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habit_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Habit habit;

    @Column(nullable = false)
    private LocalDate date;

    protected CheckIn() {
    }

    public CheckIn(Habit habit, LocalDate date) {
        this.habit = habit;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public Habit getHabit() {
        return habit;
    }

    public LocalDate getDate() {
        return date;
    }
}
