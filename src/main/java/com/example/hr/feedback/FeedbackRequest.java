package com.example.hr.feedback;

import jakarta.validation.constraints.NotBlank;

public record FeedbackRequest(@NotBlank String text, boolean polishWithAi) {}
