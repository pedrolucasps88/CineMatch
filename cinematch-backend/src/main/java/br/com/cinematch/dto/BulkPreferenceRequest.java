package br.com.cinematch.dto;
import java.util.List;

public record BulkPreferenceRequest(
    Long userId,
    List<PreferenceRequest> preferences
) {}