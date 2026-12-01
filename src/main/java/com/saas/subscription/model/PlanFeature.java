package com.saas.subscription.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plan_feature")
@Data
@NoArgsConstructor
public class PlanFeature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String planCode;
    private String featureKey;
    private boolean enabled = true;
}
