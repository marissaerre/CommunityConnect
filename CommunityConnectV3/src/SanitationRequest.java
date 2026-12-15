/** Tracks sanitation issues and calculates their priority from severity and days reported. */
	public class SanitationRequest extends ServiceRequest {
	    private String sanitationType;

	    /** Sets the shared request details, validates the sanitation type, and calculates the initial priority. */

	    public SanitationRequest(String requesterName, String location,
	                             String description, int daysReported, int severity,
	                             String sanitationType) {
	        super(requesterName, location, description, daysReported, severity);
	        setSanitationType(sanitationType);
	        refreshPriority();
	    }

	    public String getSanitationType() {
	        return sanitationType;
	    }

	    public void setSanitationType(String sanitationType) {
	        String type = sanitationType.trim().toUpperCase();

	        if (!type.equals("TRASH") && !type.equals("ILLEGAL DUMPING")
	                && !type.equals("WASTE")) {
	            throw new IllegalArgumentException(
	                    "Sanitation type must be TRASH, ILLEGAL DUMPING, or WASTE.");
	        }

	        this.sanitationType = type;
	    }

	    // Check HIGH first so it takes precedence over MEDIUM.
	    @Override
	    public String calculatePriority() {
	        int days = getDaysReported();
	        int severity = getSeverity();

	        if (severity == 3 || days > 7) {
	            return "HIGH";
	        }
	        if (severity == 2 || days >= 4) {
	            return "MEDIUM";
	        }
	        return "LOW";
	    }

	    @Override
	    public String toString() {
	        return formatSummary("Sanitation", "Sanitation Type: " + sanitationType);
	    }
	}


