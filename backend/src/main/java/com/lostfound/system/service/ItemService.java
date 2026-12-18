package com.lostfound.system.service;
import com.lostfound.system.dto.*;
import com.lostfound.system.entity.*;
import com.lostfound.system.enums.*;
import com.lostfound.system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @RequiredArgsConstructor
public class ItemService {
 private final ItemRepository items; private final UserRepository users;
 private User user(String email){return users.findByEmail(email).orElseThrow(()->new NoSuchElementException("User not found"));}
 private Item get(Long id){return items.findById(id).orElseThrow(()->new NoSuchElementException("Item not found"));}
 private ItemResponse map(Item i){return new ItemResponse(i.getId(),i.getTitle(),i.getDescription(),i.getCategory(),i.getLocation(),i.getImageUrl(),i.getEventDate(),i.getType(),i.getStatus(),i.getOwner().getFullName(),i.getCreatedAt());}
 @Transactional(readOnly=true) public List<ItemResponse> all(){return items.findByStatus(ItemStatus.ACTIVE).stream().map(this::map).toList();}
 @Transactional(readOnly=true) public ItemResponse one(Long id){return map(get(id));}
 @Transactional(readOnly=true) public List<ItemResponse> search(String q){return items.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(q,q).stream().filter(i->i.getStatus()==ItemStatus.ACTIVE).map(this::map).toList();}
 @Transactional(readOnly=true) public List<ItemResponse> mine(String email){return items.findByOwnerId(user(email).getId()).stream().map(this::map).toList();}
 @Transactional public ItemResponse create(ItemRequest r,String email){Item i=new Item(); apply(i,r); i.setOwner(user(email)); return map(items.save(i));}
 @Transactional public ItemResponse update(Long id,ItemRequest r,String email){Item i=get(id); if(!i.getOwner().getEmail().equals(email))throw new SecurityException("Not your item"); if(i.getStatus()!=ItemStatus.ACTIVE)throw new IllegalStateException("Only active items can be updated"); apply(i,r); return map(items.save(i));}
 @Transactional public void delete(Long id,String email){Item i=get(id);if(!i.getOwner().getEmail().equals(email))throw new SecurityException("Not your item");items.delete(i);}
 private void apply(Item i,ItemRequest r){i.setTitle(r.title());i.setDescription(r.description());i.setCategory(r.category());i.setLocation(r.location());i.setImageUrl(r.imageUrl());i.setEventDate(r.eventDate());i.setType(r.type());}
}
