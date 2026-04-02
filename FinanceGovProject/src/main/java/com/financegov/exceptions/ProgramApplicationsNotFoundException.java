package com.financegov.exceptions;


@SuppressWarnings("serial")
public class ProgramApplicationsNotFoundException extends RuntimeException {
    public ProgramApplicationsNotFoundException(Long programId) {
        super("No Subsidy Applications found for Program ID " + programId);
    }
}