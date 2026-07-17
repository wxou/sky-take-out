package com.freshgo.service.impl;

import com.freshgo.context.BaseContext;
import com.freshgo.entity.AddressBook;
import com.freshgo.exception.AddressBookBusinessException;
import com.freshgo.mapper.AddressBookMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressBookServiceImplTest {

    private static final Long USER_ID = 2001L;
    private static final Long ADDRESS_ID = 3001L;

    @Mock
    private AddressBookMapper addressBookMapper;

    @InjectMocks
    private AddressBookServiceImpl addressBookService;

    @AfterEach
    void clearContext() {
        BaseContext.removeCurrentId();
    }

    @Test
    void getByIdShouldBeScopedToCurrentUser() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook expected = AddressBook.builder().id(ADDRESS_ID).userId(USER_ID).build();
        when(addressBookMapper.getByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(expected);

        assertEquals(expected, addressBookService.getById(ADDRESS_ID));
    }

    @Test
    void updateShouldRejectAddressOwnedByAnotherUser() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook addressBook = AddressBook.builder().id(ADDRESS_ID).userId(USER_ID + 1).build();
        when(addressBookMapper.update(addressBook)).thenReturn(0);

        assertThrows(AddressBookBusinessException.class, () -> addressBookService.update(addressBook));
        assertEquals(USER_ID, addressBook.getUserId());
    }

    @Test
    void deleteShouldIncludeCurrentUser() {
        BaseContext.setCurrentId(USER_ID);
        when(addressBookMapper.deleteByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(1);

        addressBookService.deleteById(ADDRESS_ID);

        verify(addressBookMapper).deleteByIdAndUserId(ADDRESS_ID, USER_ID);
    }

    @Test
    void setDefaultShouldNotClearDefaultsWhenTargetIsNotOwned() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook addressBook = AddressBook.builder().id(ADDRESS_ID).build();
        when(addressBookMapper.getByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(null);

        assertThrows(AddressBookBusinessException.class, () -> addressBookService.setDefault(addressBook));

        verify(addressBookMapper, never()).updateIsDefaultByUserId(addressBook);
        verify(addressBookMapper, never()).setDefaultByIdAndUserId(ADDRESS_ID, USER_ID);
    }
}
