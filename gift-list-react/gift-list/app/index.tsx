import { Person, PersonList } from "@/lib/database";
import { EditPersonModal } from "@/lib/editPersonModal";
import { useEffect, useState } from "react";
import {View, StyleSheet, TouchableOpacity, FlatList, Text } from "react-native";
import FontAwesome6 from "react-native-vector-icons/FontAwesome6";
import { getReadableDate } from "@/lib/utils";
import { GestureHandlerRootView, Swipeable } from "react-native-gesture-handler";
import * as Notifications from 'expo-notifications';

Notifications.setNotificationHandler({
  handleNotification: async () => ({
    shouldPlaySound: false,
    shouldSetBadge: false,
    shouldShowBanner: true,
    shouldShowList: true,
  }),
});

function sortPersonsByDate(persons: Person[]) {
  // Sort persons by date (ignoring year), soonest first, null dates last
  // Dates that have already occurred this year should be moved to the end of the list
  const currentMonthDay: number = (new Date().getMonth() + 1) * 100 + new Date().getDate();

  persons.sort((a: Person, b: Person) => {
    if (a.date && b.date) {
      const aMonthDay = (a.date.getMonth() + 1) * 100 + a.date.getDate();
      const bMonthDay = (b.date.getMonth() + 1) * 100 + b.date.getDate();
      const aPast = aMonthDay < currentMonthDay;
      const bPast = bMonthDay < currentMonthDay;

      if (aPast && !bPast) {
        return 1;
      } else if (!aPast && bPast) {
        return -1;
      } else {
        return aMonthDay - bMonthDay;
      }
    } else if (a.date) {
      return -1;
    } else if (b.date) {
      return 1;
    } else {
      return 0;
    }
  });

  return persons;
}

export default function Index() {
  const [modalVisible, setModalVisible] = useState(false);
  const [editingPerson, setEditingPerson] = useState<Person>(new Person());
  const [persons, setPersons] = useState<Person[]>([]);

  const [personList] = useState(new PersonList());

  useEffect(() => {
    // Load saved data on mount
    personList.loadFromStorage().then(() => {
      setPersons(sortPersonsByDate(personList.getAll()));
    });
  }, []);


  const openAddModal = () => {
    setEditingPerson(new Person());
    setModalVisible(true);
  };

  const openEditModal = (person: Person) => {
    setEditingPerson(person);
    setModalVisible(true);
  };

  const setNotifications = () => {
    // Clear all existing notifications
    Notifications.cancelAllScheduledNotificationsAsync();

    // Schedule notifications for each person with a date
    persons.forEach((person) => {
      if (person.date) {
        const now = new Date();
        let nextBirthday = new Date(person.date);
        nextBirthday.setFullYear(now.getFullYear());

        // If birthday has already occurred this year, set for next year
        if (nextBirthday < now) {
          nextBirthday.setFullYear(now.getFullYear() + 1);
        }

        // Schedule notification for one month before birthday
        const monthNotificationDate = new Date(nextBirthday);
        monthNotificationDate.setMonth(monthNotificationDate.getMonth() - 1);

        Notifications.scheduleNotificationAsync({
          content: {
            title: `Birthday in one month"}`,
            body: person.name ? `${person.name} (${getReadableDate(person.date, person.useYear)})` : "",
            sound: true,
          },
          trigger: {date: monthNotificationDate, type: Notifications.SchedulableTriggerInputTypes.DATE},
        });

        // Schedule notification for one week before birthday
        const weekNotificationDate = new Date(nextBirthday);
        weekNotificationDate.setDate(weekNotificationDate.getDate() - 7);

        Notifications.scheduleNotificationAsync({
          content: {
            title: `Birthday in one week"}`,
            body: person.name ? `${person.name} (${getReadableDate(person.date, person.useYear)})` : "",
            sound: true,
          },
          trigger: {date: weekNotificationDate, type: Notifications.SchedulableTriggerInputTypes.DATE},
        });
      }
    });
  };

  const submitEdit = (person: Person) => {
    personList.upsertPerson(person);
    setModalVisible(false);
    setPersons(sortPersonsByDate(personList.getAll()));
    personList.saveToStorage();
    setNotifications();
  };

  const onDelete = (uuid: string) => {
    personList.deletePerson(uuid);
    setPersons(sortPersonsByDate(personList.getAll()));
    personList.saveToStorage();
    setNotifications();
  };

  return (
    <GestureHandlerRootView style={styles.container}>
      <TouchableOpacity style={styles.fab} onPress={() => openAddModal()}>
        <FontAwesome6 name="plus" size={24} color="white"/>
      </TouchableOpacity>

      <FlatList style={{width: "100%"}}
        data={persons}
        keyExtractor={(item) => item.uuid}
        renderItem={({ item }) => (
          <Swipeable
            renderRightActions={() => (
              <TouchableOpacity style={styles.deleteButton} onPress={() => onDelete(item.uuid)}>
                <FontAwesome6 name="trash" size={24} color="grey"/>
              </TouchableOpacity>
            )}
          >
            <View>
              {item.giftIdeas === "" && (
                <FontAwesome6 name="exclamation" size={24} color="grey" style={styles.exclamationIcon} />
              )}
              <TouchableOpacity style={styles.personItem} onPress={() => openEditModal(item)}>
                <Text style={styles.personName}>{item.name || "No name set"}</Text>
                <Text style={styles.personDate}>{item.date ? getReadableDate(item.date, item.useYear) : "No birthday set"}</Text>
              </TouchableOpacity>
            </View>
          </Swipeable>
        )}
      />

      <EditPersonModal visible={modalVisible} onClose={() => setModalVisible(false)} editingPerson={editingPerson} onSubmit={(person) => submitEdit(person)}/>
    </GestureHandlerRootView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  fab: {
    position: 'absolute',
    bottom: 30,
    right: 30,
    backgroundColor: '#6200ee', // Material purple
    width: 60,
    height: 60,
    borderRadius: 30,
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 5, // Android shadow
    shadowColor: '#000', // iOS shadow
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.3,
    shadowRadius: 3,
    zIndex: 100,
  },
  personItem: {
    padding: 15,
    borderBottomWidth: 1,
    borderColor: '#eee',
  },
  personName: {
    fontSize: 16,
    textAlign: 'center',
  },
  personDate: {
    fontSize: 12,
    color: '#666',
    textAlign: 'center',
  },
  deleteButton: {
    justifyContent: 'center',
    alignItems: 'center',
    width: 80,
  },
  exclamationIcon: {
    position: 'absolute',
    left: 16,
    top: '50%',
    marginTop: -12, // half icon size to center vertically
    zIndex: 2,
  },
});
