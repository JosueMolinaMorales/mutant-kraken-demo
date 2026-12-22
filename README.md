# mutant-kraken-demo

A small Kotlin shop service (pricing, cart, inventory, checkout) used to show [mutant-kraken](https://github.com/JosueMolinaMorales/mutant-kraken) in a realistic setup: a Gradle project, JUnit 5 tests, and a GitHub Actions job that runs mutation testing on every push and pull request.

The tests here are decent but not complete. That is on purpose, so the mutation report has real survivors to look at.

## What is in the project

| Package | What it does |
|---|---|
| `com.example.shop.pricing` | Discount rules, tax by region, price breakdown with shipping |
| `com.example.shop.cart` | Cart with a per-SKU quantity limit and a distinct-SKU limit |
| `com.example.shop.inventory` | Stock, reservations, release and commit |
| `com.example.shop.util` | `Money` (cents, rounding, split) and `Validation` |
| `com.example.shop` | `Checkout`: reserve stock, then price the cart |

Requirements: JDK 17 or newer. The Gradle wrapper (8.11.1) downloads Gradle for you.

```sh
./gradlew test
```

## Run mutant-kraken locally

Install it (needs a Rust toolchain):

```sh
cargo install --git https://github.com/JosueMolinaMorales/mutant-kraken mutant-kraken --locked
```

Run it in the project root:

```sh
mutant-kraken mutate . --seed 42
open mutant-kraken-dist/report.html
```

`--seed 42` makes the run repeatable. `mutantkraken.config.json` lists all operators and uses the default ignore rules. `test_timeout_secs` is not set, so the tool measures a baseline test run and picks the per-mutant timeout itself.

Output goes to `mutant-kraken-dist/` (git-ignored): `report.html`, `mutation-report.json` (Stryker report schema) and `output.csv`.

mutant-kraken only runs `<FileName>Test` for each mutated file, so `Cart.kt` is checked by `CartTest.kt`. Keep that naming when you add code.

## What the workflow does

`.github/workflows/mutation.yml` runs on push to `main`, on pull requests and by hand (`workflow_dispatch`):

1. Check out, set up Temurin 17 and the Gradle cache.
2. Install mutant-kraken from its `main` branch with `cargo install --git`. The binary is cached per commit of mutant-kraken `main`.
3. `./gradlew test`.
4. `mutant-kraken mutate . --seed 42 --threshold 70`. The step fails (exit code 2) when the score is below 70, after the reports are written.
5. Upload `report.html`, `mutation-report.json`, `output.csv` as the `mutant-kraken-report` artifact, even when the threshold fails.
6. If the tool wrote `mutation-report.sarif`, upload it to code scanning so survivors show up as annotations on the pull request. Older builds of mutant-kraken do not write that file, and then this step is skipped.

`.github/workflows/ci.yml` is a plain `./gradlew test`.

To read a report from CI: open the run, scroll to **Artifacts**, download `mutant-kraken-report`, open `report.html`.

## Reading the results

Current score on `main`, seed 42: **71.7%** (203 killed, 80 survived, 72 did not compile, 355 mutants).

The score is `(killed + timeout) / (killed + timeout + survived)`. Mutants that do not compile are left out.

| File | Killed / scored |
|---|---|
| `Money.kt` | 56 / 56 |
| `Cart.kt` | 24 / 33 |
| `Validation.kt` | 31 / 45 |
| `PriceCalculator.kt` | 30 / 50 |
| `Inventory.kt` | 42 / 62 |
| `Checkout.kt` | 2 / 5 |

`Money.kt` is the example of a well-tested file: every mutant dies.

Some survivors and what they mean:

- `Cart.kt:24` `newQuantity > maxQuantityPerSku` became `>=`. `CartTest` adds 3 and then 2 to a limit of 4, which is over the limit. No test adds exactly the limit. Boundary not tested.
- `PriceCalculator.kt:19` `FREE_SHIPPING_FROM = 5000L` became `4999L`, and line 36 `net >= FREE_SHIPPING_FROM` became `>`. Tests use a 2000 order and a 20000 order. Nothing sits at the edge.
- `Checkout.kt:27` `coupon == "SAVE-EXEMPT"` was changed to another string. No test passes a coupon, so the tax exempt path is untested. Branch not tested.
- `DiscountRule.kt:28` `subtotalCents / itemCount * free` has several arithmetic survivors. The test only checks `discountFor(...) > 0`. Assertion too weak: assert the exact amount.

Kill a survivor by adding the missing test, then run again.

## Links

- Tool: [JosueMolinaMorales/mutant-kraken](https://github.com/JosueMolinaMorales/mutant-kraken)
