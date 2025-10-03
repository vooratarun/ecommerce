package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.Addresses;
import io.bootify.ecommerce.domain.User;
import io.bootify.ecommerce.events.BeforeDeleteUser;
import io.bootify.ecommerce.model.AddressesDTO;
import io.bootify.ecommerce.repos.AddressesRepository;
import io.bootify.ecommerce.repos.UserRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class AddressesService {

    private final AddressesRepository addressesRepository;
    private final UserRepository userRepository;

    public AddressesService(final AddressesRepository addressesRepository,
            final UserRepository userRepository) {
        this.addressesRepository = addressesRepository;
        this.userRepository = userRepository;
    }

    public List<AddressesDTO> findAll() {
        final List<Addresses> addresseses = addressesRepository.findAll(Sort.by("addressId"));
        return addresseses.stream()
                .map(addresses -> mapToDTO(addresses, new AddressesDTO()))
                .toList();
    }

    public AddressesDTO get(final Long addressId) {
        return addressesRepository.findById(addressId)
                .map(addresses -> mapToDTO(addresses, new AddressesDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final AddressesDTO addressesDTO) {
        final Addresses addresses = new Addresses();
        mapToEntity(addressesDTO, addresses);
        return addressesRepository.save(addresses).getAddressId();
    }

    public void update(final Long addressId, final AddressesDTO addressesDTO) {
        final Addresses addresses = addressesRepository.findById(addressId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(addressesDTO, addresses);
        addressesRepository.save(addresses);
    }

    public void delete(final Long addressId) {
        final Addresses addresses = addressesRepository.findById(addressId)
                .orElseThrow(NotFoundException::new);
        addressesRepository.delete(addresses);
    }

    private AddressesDTO mapToDTO(final Addresses addresses, final AddressesDTO addressesDTO) {
        addressesDTO.setAddressId(addresses.getAddressId());
        addressesDTO.setLine1(addresses.getLine1());
        addressesDTO.setLine2(addresses.getLine2());
        addressesDTO.setCity(addresses.getCity());
        addressesDTO.setState(addresses.getState());
        addressesDTO.setPostalCode(addresses.getPostalCode());
        addressesDTO.setCountry(addresses.getCountry());
        addressesDTO.setIsDefault(addresses.getIsDefault());
        addressesDTO.setCreatedAt(addresses.getCreatedAt());
        addressesDTO.setUpdatedAt(addresses.getUpdatedAt());
        addressesDTO.setUser(addresses.getUser() == null ? null : addresses.getUser().getUserId());
        return addressesDTO;
    }

    private Addresses mapToEntity(final AddressesDTO addressesDTO, final Addresses addresses) {
        addresses.setLine1(addressesDTO.getLine1());
        addresses.setLine2(addressesDTO.getLine2());
        addresses.setCity(addressesDTO.getCity());
        addresses.setState(addressesDTO.getState());
        addresses.setPostalCode(addressesDTO.getPostalCode());
        addresses.setCountry(addressesDTO.getCountry());
        addresses.setIsDefault(addressesDTO.getIsDefault());
        addresses.setCreatedAt(addressesDTO.getCreatedAt());
        addresses.setUpdatedAt(addressesDTO.getUpdatedAt());
        final User user = addressesDTO.getUser() == null ? null : userRepository.findById(addressesDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user not found"));
        addresses.setUser(user);
        return addresses;
    }

    public boolean userExists(final Long userId) {
        return addressesRepository.existsByUserUserId(userId);
    }

    @EventListener(BeforeDeleteUser.class)
    public void on(final BeforeDeleteUser event) {
        final ReferencedException referencedException = new ReferencedException();
        final Addresses userAddresses = addressesRepository.findFirstByUserUserId(event.getUserId());
        if (userAddresses != null) {
            referencedException.setKey("user.addresses.user.referenced");
            referencedException.addParam(userAddresses.getAddressId());
            throw referencedException;
        }
    }

}
