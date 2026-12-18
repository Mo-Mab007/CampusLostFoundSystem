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
 * Developed by: Mohamed. 
 * Shared class between the model and the database: an item that was found on campus.
 */
package model;

/** Status of a found item. RETURNED may only be set after a claim is verified. */
public enum ItemStatus {
    STORED, CLAIMED, DISPOSED, RETURNED
}
