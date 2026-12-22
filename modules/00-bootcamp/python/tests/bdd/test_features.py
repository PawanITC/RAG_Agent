"""Bind every shared Gherkin feature (modules/00-bootcamp/shared/features) to pytest."""

from pytest_bdd import scenarios

from tests.conftest import SHARED_DIR

scenarios(str(SHARED_DIR / "features"))
