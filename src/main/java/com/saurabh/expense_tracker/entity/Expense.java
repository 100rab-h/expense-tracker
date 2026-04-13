package com.saurabh.expense_tracker.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Data
@Table(name = "expense")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private Date date;

    @Column(nullable = false, length = 200)
    private String description;

    @Column(name = "crt_dt", nullable = false)
    private Timestamp crtDt;

    @Column(name = "active_flag", nullable = false, precision = 1, scale = 0)
    private Integer activeFlag;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_expense_user"))
    private User user;

    @PrePersist
    public void prePersist() {
        if (this.crtDt == null) {
            this.crtDt = new Timestamp(System.currentTimeMillis());
        }

        this.activeFlag = 1;
    }
}
