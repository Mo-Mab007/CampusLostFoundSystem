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
 * Shared class between the model and the database: a claim on a stored item.
 */
package model;

/** Status of a claim in the review process. */
public enum ClaimStatus {
    PENDING, VERIFIED, REJECTED
}
