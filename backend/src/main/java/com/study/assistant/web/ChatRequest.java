package com.study.assistant.web;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String message) {}