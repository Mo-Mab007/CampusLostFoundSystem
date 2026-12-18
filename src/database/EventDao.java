/*
 * Campus Lost and Found System
 * Team members:
 *   - Mohamed Mabrouk - [25102402]
 *   - Abdullah Ibrahim - [25102335]
 *   - Jana Ibrahim - [25102376]
 *   - Rodina Ayman - [25102337]
 *   - Youssef Nasr - [25102386]
 *   - Farah Tawfik - [25100243]
 *
 * Developed by: Mohamed. Table: status_events (history of items and claims).
 */
package database;

import model.StatusEvent;
import structures.MyList;

public class EventDao {
    private final DatabaseManager db;

    public EventDao(DatabaseManager db) { 
        this.db = db; 
    }

    /** Insert a new history event row. Return true on success. */
    public boolean saveEvent(StatusEvent e) {
        return db.executeUpdate("INSERT INTO status_events (event_id, item_id, timestamp, actor, action, old_status, new_status, note) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                e.getEventId(), e.getItemId(), e.getTimestamp(), e.getActor(), e.getAction(),
                e.getOldStatus(), e.getNewStatus(), e.getNote()) > 0;
    }

    /** All events, ordered by eventId (the order they happened). Empty list when none. */
    public MyList<StatusEvent> loadAllEvents() {
        return db.query("SELECT event_id, item_id, timestamp, actor, action, old_status, new_status, note FROM status_events ORDER BY event_id",
                rs -> new StatusEvent(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8)));
    }
}
