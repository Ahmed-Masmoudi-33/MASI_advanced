package tn.iit.gestionstages.application.dto.response;

import java.util.Map;

public record ErreurResponse(int status, String error, String message, Map<String, String> fieldErrors) {}
