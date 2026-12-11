package Users;

import static Users.UserPermission.*;

import java.util.Map;
import java.util.Set;

public class PermissionService {

    private static final Map<UserRole, Set<UserPermission>> MAP = Map.of(
            UserRole.MERCHANT,       Set.of(CREATE_SHIPMENT, TRACK_OWN_SHIPMENT, START_RETURN),
            UserRole.DISPATCH_STAFF, Set.of(MANAGE_PICKUPS, VIEW_ALL_SHIPMENTS),
            UserRole.CUSTOMER,       Set.of(TRACK_OWN_SHIPMENT, START_RETURN),
            UserRole.ADMIN,          Set.of(UserPermission.values())
    );

    public static boolean can(User u, UserPermission p) {
        return MAP.get(u.getRole()).contains(p);
    }
}