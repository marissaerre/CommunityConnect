/** Tracks a road issue and determines its priority from severity and days reported. */

public class RoadRequest extends ServiceRequest {
	private String roadCondition;

	/** Initializes the shared request details, validates the road condition, and sets the initial priority. */
	
	public RoadRequest(String requesterName, String location, String description, int daysReported, int severity,
			String roadCondition) {
		super(requesterName, location, description, daysReported, severity);
		setRoadCondition(roadCondition);
		refreshPriority();
	}

	public String getRoadCondition() {
		return roadCondition;
	}

	public void setRoadCondition(String roadCondition) {
		String condition = roadCondition.trim().toUpperCase();

		if (!condition.equals("POTHOLE") && !condition.equals("SIDEWALK") && !condition.equals("ROAD DAMAGE")) {
			throw new IllegalArgumentException("Road condition must be POTHOLE, SIDEWALK, or ROAD DAMAGE.");
		}

		this.roadCondition = condition;
	}

	// Check HIGH first because a request can meet both conditions.
	@Override
	public String calculatePriority() {
		int days = getDaysReported();
		int severity = getSeverity();

		if (severity == 3 || days > 5) {
			return "HIGH";
		}
		if (severity == 2 || days >= 3) {
			return "MEDIUM";
		}
		return "LOW";
	}

	@Override
	public String toString() {
		return formatSummary("Road", "Road Condition: " + roadCondition);
	}
}
