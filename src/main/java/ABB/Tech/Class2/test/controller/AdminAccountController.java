package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.request.ChangeRoleRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;
import ABB.Tech.Class2.test.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Admin accounts", description = "ADMIN only: manage accounts, roles and tokens")
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")      // second lock: protected even if the URL rule is removed
public class AdminAccountController {

    private final AccountService accountService;

    @Operation(summary = "List accounts", description = "Optional filter: ?role=MANAGER")
    @GetMapping
    public List<AccountResponse> list(@RequestParam(required = false) Role role) {
        return accountService.findAll(role);
    }

    @Operation(summary = "Change a role",
            description = "All tokens of the account are revoked (ADMIN_REVOKE). 409 ERR-2715 for your own account.")
    @PatchMapping("/{id}/role")
    public AccountResponse changeRole(@PathVariable Long id,
                                      @RequestBody @Valid ChangeRoleRequest request,
                                      @AuthenticationPrincipal AuthPrincipal admin) {
        return accountService.changeRole(id, request.role(), admin);
    }

    @Operation(summary = "Disable an account", description = "Also revokes all its tokens. 409 ERR-2715 for yourself.")
    @PatchMapping("/{id}/disable")
    public AccountResponse disable(@PathVariable Long id, @AuthenticationPrincipal AuthPrincipal admin) {
        return accountService.disable(id, admin);
    }

    @Operation(summary = "Enable an account")
    @PatchMapping("/{id}/enable")
    public AccountResponse enable(@PathVariable Long id) {
        return accountService.enable(id);
    }

    @Operation(summary = "Revoke all tokens of an account")
    @PostMapping("/{id}/revoke-tokens")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeTokens(@PathVariable Long id) {
        accountService.revokeTokens(id);
    }
}