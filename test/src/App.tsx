import React, { useState, useCallback } from 'react';

import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import { Didomi, DidomiEventType } from '@didomi/react-native';
import Methods from './Methods';
import Getters from './Getters';
import GettersParams from './GettersParams';
import Setters from './Setters';
import SetUser from './SetUser';
import CurrentUserStatusTransactionsList from './CurrentUserStatusTransactionsList';
import { TestEvent } from './Types';
import InitializeMethods from './InitializeMethods';
import ErrorBoundary from './ErrorBoundary';

function App() {
  const MAX_EVENTS_DISPLAYED = 6;

  const [receivedEvents, setReceivedEvents] = useState<TestEvent[]>([]);

  const [sdkStatus, setSdkStatus] = useState("NOT_READY");

  const pushReceivedEvent = useCallback((event: TestEvent) => {
    setReceivedEvents(prevEvents => {
      const newEvents = [...prevEvents, event];
      return newEvents.length > MAX_EVENTS_DISPLAYED
        ? newEvents.slice(-MAX_EVENTS_DISPLAYED)
        : newEvents;
    });
  }, [MAX_EVENTS_DISPLAYED]);

  const registerListener = useCallback((eventType: DidomiEventType) => {
    Didomi.addEventListener(eventType, (data: any) => {
      pushReceivedEvent({ name: eventType, data });
      console.log('event received: ' + eventType);
      if (typeof data != "undefined" && data != "") {
        console.log(' -> data : ' + data);
      }
    });
  }, [pushReceivedEvent]);

  const registerAllListeners = useCallback(() => {
    Didomi.removeAllEventListeners();

    registerListener(DidomiEventType.CONSENT_CHANGED);
    registerListener(DidomiEventType.ERROR);
    registerListener(DidomiEventType.HIDE_NOTICE);
    registerListener(DidomiEventType.NOTICE_CLICK_AGREE);
    registerListener(DidomiEventType.NOTICE_CLICK_DISAGREE);
    registerListener(DidomiEventType.NOTICE_CLICK_MORE_INFO);
    registerListener(DidomiEventType.NOTICE_CLICK_PRIVACY_POLICY);
    registerListener(DidomiEventType.NOTICE_CLICK_VIEW_VENDORS);
    registerListener(DidomiEventType.PREFERENCES_CLICK_AGREE_TO_ALL);
    registerListener(DidomiEventType.PREFERENCES_CLICK_AGREE_TO_ALL_PURPOSES);
    registerListener(DidomiEventType.PREFERENCES_CLICK_AGREE_TO_ALL_VENDORS);
    registerListener(DidomiEventType.PREFERENCES_CLICK_CATEGORY_AGREE);
    registerListener(DidomiEventType.PREFERENCES_CLICK_CATEGORY_DISAGREE);
    registerListener(DidomiEventType.PREFERENCES_CLICK_DISAGREE_TO_ALL);
    registerListener(DidomiEventType.PREFERENCES_CLICK_DISAGREE_TO_ALL_PURPOSES);
    registerListener(DidomiEventType.PREFERENCES_CLICK_DISAGREE_TO_ALL_VENDORS);
    registerListener(DidomiEventType.PREFERENCES_CLICK_PURPOSE_AGREE);
    registerListener(DidomiEventType.PREFERENCES_CLICK_PURPOSE_DISAGREE);
    registerListener(DidomiEventType.PREFERENCES_CLICK_RESET_ALL_PURPOSES);
    registerListener(DidomiEventType.PREFERENCES_CLICK_SAVE_CHOICES);
    registerListener(DidomiEventType.PREFERENCES_CLICK_VENDOR_AGREE);
    registerListener(DidomiEventType.PREFERENCES_CLICK_VENDOR_DISAGREE);
    registerListener(DidomiEventType.PREFERENCES_CLICK_VENDOR_SAVE_CHOICES);
    registerListener(DidomiEventType.PREFERENCES_CLICK_VIEW_PURPOSES);
    registerListener(DidomiEventType.PREFERENCES_CLICK_VIEW_VENDORS);
    registerListener(DidomiEventType.READY);
    registerListener(DidomiEventType.SHOW_NOTICE);
    registerListener(DidomiEventType.HIDE_PREFERENCES);
    registerListener(DidomiEventType.SHOW_PREFERENCES);
    // Disabled to allow testing other events. TODO These events could be printed somewhere else if needed
    //registerListener(DidomiEventType.SYNC_DONE);
    //registerListener(DidomiEventType.SYNC_ERROR);
    registerListener(DidomiEventType.LANGUAGE_UPDATED);
    registerListener(DidomiEventType.LANGUAGE_UPDATE_FAILED);
    registerListener(DidomiEventType.INTEGRATION_ERROR);
    registerListener(DidomiEventType.SHOW_WIDGET);
    registerListener(DidomiEventType.HIDE_WIDGET);
    registerListener(DidomiEventType.WIDGET_SWITCH_LAYER);
    registerListener(DidomiEventType.WIDGET_CUSTOM_ACTION);
    registerListener(DidomiEventType.WIDGET_ERROR);
    registerListener(DidomiEventType.CONSENT_UI_READY);
    registerListener(DidomiEventType.CONSENT_UI_FINISHED);
  }, [registerListener]);

  React.useEffect(() => {
    registerAllListeners();

    async function init() {
      await Didomi.initializeWithParameters({
        apiKey: "9bf8a7e4-db9a-4ff2-a45c-ab7d2b6eadba",
        noticeId: "Ar7NPQ72"
      });
      console.log('Finished init');

      Didomi.onReady().then(() => {
        setSdkStatus("READY");
      });
    }
    init();

    // Cleanup on unmount
    return () => {
      Didomi.removeAllEventListeners();
    };
  }, [registerAllListeners]);

  function displayEvents() {
    return receivedEvents.map((event)=>{
        return(
            "\n> " + event.name
              + (event.data ? "\n  " + JSON.stringify(event.data) : "")
        )
    })
  }

  return (
    <ErrorBoundary>
      <SafeAreaProvider>
        <SafeAreaView style={{ flex: 1 }}>
          <View style={styles.title}>
            <Text testID='ready-result' style={styles.title}>
              SDK STATUS: {sdkStatus}
            </Text>
            <Text style={styles.title}>
              LAST RECEIVED EVENTS:
              { displayEvents() }
            </Text>
          </View>
          <ScrollView>
            <View style={styles.container}>
              <Text style={styles.title}>INITIALIZE</Text>
              <InitializeMethods
                updateSdkState={setSdkStatus}
               />
              <Text style={styles.title}>METHODS</Text>
              <Methods
                onEventReceived={(eventName: string) => pushReceivedEvent({ name: eventName }) }
                registerAllListeners={() => registerAllListeners() }
               />
              <Text style={styles.title}>GETTERS</Text>
              <Getters />
              <Text style={styles.title}>GETTERS PARAMS</Text>
              <GettersParams />
              <Text style={styles.title}>SETTERS</Text>
              <Setters />
              <Text style={styles.title}>Current User Status Transactions</Text>
              <CurrentUserStatusTransactionsList />
              <Text style={styles.title}>SET USER</Text>
              <SetUser />
            </View>
          </ScrollView>
        </SafeAreaView>
      </SafeAreaProvider>
    </ErrorBoundary>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  title: {
    fontWeight: 'bold',
    marginTop: 20,
    marginBottom: 5,
    alignItems: 'center',
  },
});

export default App;
