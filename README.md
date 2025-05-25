# Navigation3 Basic Sample

Compose + Navigation3 기초만 보기 위한 아주 작은 샘플 앱입니다.

## 핵심 개념

- `NavKey`: 화면을 표현하는 타입 안전 key
- `backStack`: 현재 화면 이동 기록
- `entryProvider`: key를 실제 Composable 화면으로 연결
- `NavDisplay`: backStack을 보고 현재 화면을 그림

## 코드에서 볼 부분

`app/src/main/java/com/example/navigation3basic/MainActivity.kt`

```kotlin
val backStack: NavBackStack<NavKey> = rememberNavBackStack(Home)

NavDisplay(
    backStack = backStack,
    entryProvider = entryProvider<NavKey> {
        entry<Home> { HomeScreen(...) }
        entry<Detail> { key -> DetailScreen(itemId = key.itemId, ...) }
        entry<Profile> { ProfileScreen(...) }
    },
)
```

화면 이동은 `backStack`을 직접 바꾸는 방식입니다.

```kotlin
backStack.add(Detail(1))    // push
backStack.removeAt(lastIndex) // pop
backStack.clear(); backStack.add(Home) // reset
```
