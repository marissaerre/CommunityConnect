/**
 * Stores the details shared by road and sanitation requests.
 * Each new request gets a unique ID and starts with REPORTED status.
 * Each subclass calculates its own priority and formats its own summary.
 */
public abstract class ServiceRequest {
	private static int nextRequestId = 1001;
	
	private int requestId;
	private String requesterName;
	private String location;
	private String description; 
	private int daysReported;
	private int severity;
	private String priority;
	private String status;
	
	public ServiceRequest(String requesterName, String location,
            String description, int daysReported, int severity) {
this.requesterName = requesterName.trim();
if (this.requesterName.isEmpty()) {
    throw new IllegalArgumentException("Requester name cannot be empty.");
}
if (!Character.isLetter(this.requesterName.charAt(0))) {
    throw new IllegalArgumentException("Requester name must start with a letter.");
}
setLocation(location);
setDescription(description);
if (daysReported < 0) {
	throw new IllegalArgumentException("Days reported cannot be negative.");
}
this.daysReported = daysReported;
setSeverity(severity);
this.status = "REPORTED";
this.requestId = nextRequestId++;
}
	public int getRequestId() {
        return requestId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public int getDaysReported() {
        return daysReported;
    }

    public int getSeverity() {
        return severity;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }
    public void setLocation(String location) {
        String cleanedLocation = location.trim();
        if (cleanedLocation.isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }
        this.location = cleanedLocation;
    }

    public void setDescription(String description) {
        String cleanedDescription = description.trim();
        if (cleanedDescription.isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        this.description = cleanedDescription;
    }

    public void setSeverity(int severity) {
        if (severity < 1 || severity > 3) {
            throw new IllegalArgumentException("Severity must be from 1 to 3.");
        }
        this.severity = severity;
    }

    public void setStatus(String status) {
        String cleanedStatus = status.trim().toUpperCase();
        if (!cleanedStatus.equals("REPORTED")
                && !cleanedStatus.equals("IN PROGRESS")
                && !cleanedStatus.equals("RESOLVED")) {
            throw new IllegalArgumentException(
                    "Status must be REPORTED, IN PROGRESS, or RESOLVED.");
        }
        this.status = cleanedStatus;
    }
    public abstract String calculatePriority();
    
    protected void refreshPriority() {
    	priority = calculatePriority();
    }
    protected String formatSummary(String type, String categoryLine) {
        StringBuilder summary = new StringBuilder();
        summary.append("Request #").append(requestId).append('\n');
        summary.append("Type: ").append(type).append('\n');
        summary.append("Requester: ").append(requesterName).append('\n');
        summary.append("Location: ").append(location).append('\n');
        summary.append("Description: ").append(description).append('\n');
        summary.append(categoryLine).append('\n');
        summary.append("Days Reported: ").append(daysReported).append('\n');
        summary.append("Severity: ").append(severity).append('\n');
        summary.append("Priority: ").append(priority).append('\n');
        summary.append("Status: ").append(status);
        return summary.toString();
    }

    @Override
    public abstract String toString();

    // Requests are duplicates if their type, location, and description match.
    @Override
    public boolean equals(Object other) {
        if (other == null || getClass() != other.getClass()) {
            return false;
        }

        ServiceRequest request = (ServiceRequest) other;
        return location.equalsIgnoreCase(request.location)
                && description.equalsIgnoreCase(request.description);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
