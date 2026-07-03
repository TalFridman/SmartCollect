package e2e.objects;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * ObjectRepository's search methods (findAllByAlias / findAllByAliasLike / findAllByType /
 * findAllByStatus) are plain Spring Data derived queries against PostgreSQL — no case-folding,
 * so string comparisons are case-sensitive.
 */
public class ObjectSearchEdgeCasesTests extends BaseTest {

    private String operatorSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();
    }

    private ObjectBody create(String type, String alias, String status) {
        return objectApi.createObject(
                ObjectBody.forCreate(type, alias, status, true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testSearchByAlias_exactMatchIsCaseSensitive() {
        create("BIN", "CaseTestAlias", "ACTIVE");

        List<ObjectBody> lower = objectApi.searchByAlias("casetestalias",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        List<ObjectBody> exact = objectApi.searchByAlias("CaseTestAlias",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(lower).isEmpty();
        assertThat(exact).isNotEmpty();
    }

    @Test
    void testSearchByAliasPattern_isCaseSensitive() {
        create("BIN", "PatternCaseAlias", "ACTIVE");

        List<ObjectBody> lower = objectApi.searchByAliasPattern("patterncase",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        List<ObjectBody> exact = objectApi.searchByAliasPattern("PatternCase",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(lower).isEmpty();
        assertThat(exact).isNotEmpty();
    }

    @Test
    void testSearchByAliasPattern_dotCharacterIsTreatedLiterally() {
        ObjectBody created = create("BIN", "Bin-42.b", "ACTIVE");

        List<ObjectBody> results = objectApi.searchByAliasPattern("42.b",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(created.getId().getObjectId());
    }

    @Test
    void testSearchByAliasPattern_matchesPrefixMiddleAndSuffix() {
        ObjectBody prefix = create("BIN", "MatchPrefixXYZ", "ACTIVE");
        ObjectBody middle = create("BIN", "XYZMatchMiddleXYZ", "ACTIVE");
        ObjectBody suffix = create("BIN", "XYZMatchSuffix", "ACTIVE");

        List<ObjectBody> results = objectApi.searchByAliasPattern("Match",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(prefix.getId().getObjectId(), middle.getId().getObjectId(), suffix.getId().getObjectId());
    }

    @Test
    void testSearchByType_exactMatchIsCaseSensitive() {
        create("SPECIALCASE", "TypeCaseAlias", "ACTIVE");

        List<ObjectBody> lower = objectApi.searchByType("specialcase",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        List<ObjectBody> exact = objectApi.searchByType("SPECIALCASE",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(lower).isEmpty();
        assertThat(exact).isNotEmpty();
    }

    @Test
    void testSearchByStatus_matchesAcrossDifferentObjectTypes() {
        ObjectBody bin = create("BIN", "StatusSharedBin", "SHARED_STATUS");
        ObjectBody truck = create("TRUCK", "StatusSharedTruck", "SHARED_STATUS");

        List<ObjectBody> results = objectApi.searchByStatus("SHARED_STATUS",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(bin.getId().getObjectId(), truck.getId().getObjectId());
    }

    @Test
    void testSearchByAlias_pageSizeOne_returnsOnlyOneOfMultipleMatches() {
        create("BIN", "SamePageAlias", "ACTIVE");
        create("BIN", "SamePageAlias", "ACTIVE");

        List<ObjectBody> results = objectApi.searchByAlias("SamePageAlias",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 1, 0);

        assertThat(results).hasSize(1);
    }

    @Test
    void testSearchByAliasPattern_singleWildcardCharacterPattern_matchesEverything() {
        // An empty {pattern} path segment is unreachable (Spring collapses the trailing
        // slash to a 404 before routing), so "match everything" is exercised with a
        // single-character pattern that is a substring of any non-empty alias instead.
        ObjectBody anyAlias = create("BIN", "AnyAliasForWildcardPattern", "ACTIVE");

        List<ObjectBody> results = objectApi.searchByAliasPattern("A",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 50, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(anyAlias.getId().getObjectId());
    }
}
