
package com.lostfound.system.service;

import com.lostfound.system.dto.*;
import com.lostfound.system.entity.*;
import com.lostfound.system.enums.*;
import com.lostfound.system.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ClaimService {

 private final ClaimRepository claims;
 private final ItemRepository items;
 private final UserRepository users;

 // Find user by email
 private User user(String e) {
  return users.findByEmail(e)
          .orElseThrow(() ->
                  new NoSuchElementException("User not found"));
 }

 // Find claim by ID
 private Claim get(Long id) {
  return claims.findById(id)
          .orElseThrow(() ->
                  new NoSuchElementException("Claim not found"));
 }

 // Convert Claim entity to ClaimResponse DTO
 private ClaimResponse map(Claim c) {
  return new ClaimResponse(
          c.getId(),
          c.getMessage(),
          c.getStatus(),
          c.getItem().getId(),
          c.getItem().getTitle(),
          c.getClaimant().getFullName(),
          c.getCreatedAt()
  );
 }

 // Create a new claim
 @Transactional
 public ClaimResponse create(Long itemId, ClaimRequest r, String email) {

  User claimant = user(email);

  Item item = items.findById(itemId)
          .orElseThrow(() ->
                  new NoSuchElementException("Item not found"));

  if (item.getOwner().getId().equals(claimant.getId())) {
   throw new IllegalArgumentException(
           "You cannot claim your own item");
  }

  if (item.getType() != ItemType.FOUND
          || item.getStatus() != ItemStatus.ACTIVE) {

   throw new IllegalStateException(
           "This found item is not available");
  }

  if (claims.existsByClaimantIdAndItemIdAndStatus(
          claimant.getId(), itemId, ClaimStatus.PENDING)) {

   throw new IllegalArgumentException(
           "Pending claim already exists");
  }

  Claim c = new Claim();

  c.setItem(item);
  c.setClaimant(claimant);
  c.setMessage(r.message());

  return map(claims.save(c));
 }

 // Get my claims
 @Transactional(readOnly = true)
 public List<ClaimResponse> mine(String e) {

  return claims.findByClaimantId(user(e).getId())
          .stream()
          .map(this::map)
          .toList();
 }

 // Get claims received by item owner
 @Transactional(readOnly = true)
 public List<ClaimResponse> received(String e) {

  return claims.findByItem_Owner_Id(user(e).getId())
          .stream()
          .map(this::map)
          .toList();
 }

 // Approve a claim
 @Transactional
 public ClaimResponse approve(Long id, String e) {

  User owner = user(e);
  Claim c = get(id);
  Item item = c.getItem();

  checkOwner(c, owner);

  if (c.getStatus() != ClaimStatus.PENDING
          || item.getStatus() != ItemStatus.ACTIVE) {

   throw new IllegalStateException(
           "Claim or item already processed");
  }

  c.setStatus(ClaimStatus.APPROVED);
  item.setStatus(ItemStatus.RETURNED);

  for (Claim other : claims.findByItemId(item.getId())) {

   if (!other.getId().equals(id)
           && other.getStatus() == ClaimStatus.PENDING) {

    other.setStatus(ClaimStatus.REJECTED);
   }
  }

  return map(c);
 }

 // Reject a claim
 @Transactional
 public ClaimResponse reject(Long id, String e) {

  User owner = user(e);
  Claim c = get(id);

  checkOwner(c, owner);

  if (c.getStatus() != ClaimStatus.PENDING) {
   throw new IllegalStateException(
           "Claim already processed");
  }

  c.setStatus(ClaimStatus.REJECTED);

  return map(c);
 }

 // Check if the current user owns the item
 private void checkOwner(Claim c, User u) {

  if (!c.getItem().getOwner().getId().equals(u.getId())) {

   throw new SecurityException(
           "Only item owner can process claims");
  }
 }
}
