# CS3809 | Independent review record

[Pull requests](https://github.com/essam-515/food-rescue-platform/pulls) · [Branches](https://github.com/essam-515/food-rescue-platform/branches/all)

Use GitHub's Files changed and Review changes on the actual diff. The reviewer records the tested commit and a concrete observation, then requests a fix or approves the reviewed version. Update each row only after that review is submitted. These reviewers are suggestions. No reviews have been submitted by the preparation tool.

| Owner | Suggested reviewer | Review and reproduce | Evidence link |
|---|---|---|---|
| ahmedalharbi084-star | essam-515 | Register and log in. Public ADMIN registration and unauthorized admin access must fail. | Pending |
| essam-515 | salman-alsubhi | Race two reservations, check pickup ownership, cancellation and photo upload. | Pending |
| salman-alsubhi | AdnanAlharbi | Confirm matching, persisted notification and no event in a separate account. | Pending |
| AdnanAlharbi | bnd14 | Start from a clean test database and reproduce the tests and delivered row. | Pending |
| bnd14 | ahmedalharbi084-star | Build the client. Use donor, volunteer and beneficiary dashboards in separate sessions. | Pending |

## Integration checklist

- [ ] Each author reviews, adapts and commits their own changes on the assigned branch.
- [ ] A teammate reviews each diff. Record the real review URL, date and tested commit.
- [ ] Compare combined branches with the working reference source. Avoid mixing old and new data models.
- [ ] Run the Maven tests, React build and isolated functional test on the combined commit.
- [ ] Record the final test evidence and a reviewed develop-to-main PR. Update the contribution table and archive.
- [ ] Link any existing iteration records. Never backdate a sprint, approval or commit.
