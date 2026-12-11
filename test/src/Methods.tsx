import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Didomi, DidomiEventType, ShowWidgetEvent, VendorStatus } from '@didomi/react-native';
import MethodCall from './MethodCall';
import { SyncReadyEvent } from '../../src/DidomiTypes';

interface MethodsProps {
  onEventReceived: (eventName: string) => any;
  registerAllListeners: () => any;
}

export default function Methods(props: MethodsProps) {
  return (
    <View style={styles.container}>
      <MethodCall
        name="reset"
        call={() => {
          Didomi.reset();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="setupUI"
        call={() => {
          Didomi.setupUI();
        }}
        test={() => {
          return true;
        }}
      />
      <MethodCall
        name="setLogLevel"
        call={() => {
          Didomi.setLogLevel(2);
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="updateSelectedLanguage"
        call={() => {
          Didomi.updateSelectedLanguage('fr');
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="showNotice"
        call={() => {
          Didomi.showNotice();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="hideNotice"
        call={() => {
          Didomi.hideNotice();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="hidePreferences"
        call={() => {
          Didomi.hidePreferences();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="showPreferences Purposes"
        call={() => {
          Didomi.showPreferences();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="showPreferences Vendors"
        call={() => {
          Didomi.showPreferences('vendors');
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="showWidget"
        call={() => {
          // The widget covers the app, so it is automatically hidden once displayed
          const onShowWidget = (event: ShowWidgetEvent) => {
            Didomi.removeEventListener(DidomiEventType.SHOW_WIDGET, onShowWidget);
            setTimeout(async () => {
              const visible = await Didomi.isWidgetVisible(event?.widgetId);
              props.onEventReceived("isWidgetVisible " + event?.widgetId + " -> " + visible);
              Didomi.hideWidget();
            }, 2000);
          };
          Didomi.addEventListener(DidomiEventType.SHOW_WIDGET, onShowWidget);
          Didomi.showWidget({ widgetId: 'widget_cpra' });
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="hideWidget"
        call={() => {
          Didomi.hideWidget();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="showConsentUI"
        call={async () => {
          // Manual mode (see "Initialize manual consent UI"): display the consent UI once it is ready.
          // It covers the app, so it is hidden automatically after a few seconds.
          const onConsentUIReady = () => {
            Didomi.removeEventListener(DidomiEventType.CONSENT_UI_READY, onConsentUIReady);
            Didomi.showConsentUI();
            setTimeout(() => {
              Didomi.hideNotice();
            }, 5000);
          };
          Didomi.addEventListener(DidomiEventType.CONSENT_UI_READY, onConsentUIReady);
          // Make sure the notice has to be displayed, then let the SDK display it
          // (setupUI is required on iOS: showNotice alone does nothing before it)
          await Didomi.reset();
          Didomi.setupUI();
        }}
        test={() => {
          return true;
        }}
      />

      <MethodCall
        name="Listen ipromote Vendor status"
        call={()=> {
          // Remove only the ipromote vendor listener if it exists, then add it
          Didomi.removeVendorStatusListener('ipromote');
          Didomi.addVendorStatusListener('ipromote', (vendorStatus: VendorStatus) => {
            props.onEventReceived("Vendor status ipromote -> " + vendorStatus.enabled);
            console.log("event received: Vendor status ipromote");
          });
        }}
        test={() => {
          return true;
        }} />

      <MethodCall
        name="Listen user sync"
        call={()=> {
          // Remove vendor listener and add sync ready listener
          Didomi.removeVendorStatusListener('ipromote');
          Didomi.addEventListener(DidomiEventType.SYNC_READY, async(data: SyncReadyEvent) => {
            console.log('event received: ' + DidomiEventType.SYNC_READY);
            let syncAcknowledged = await data.syncAcknowledged();
            console.log(' --> Acknowledged : ' + syncAcknowledged);
            props.onEventReceived("Sync Ready, OUID? " + data.organizationUserId + ", status applied? " + data.statusApplied + ", acknowledged? "+syncAcknowledged);
            let nextSyncAcknowledged = await data.syncAcknowledged();
            // Should not be displayed because of previous error
            props.onEventReceived("Sync Ready, acknowledge 2: " + nextSyncAcknowledged);
          });
        }}
        test={() => {
          return true;
        }} />

      <MethodCall
        name="Restore event listeners"
        call={() => {
          Didomi.removeVendorStatusListener('ipromote');
          props.registerAllListeners();
        }}
        test={() => {
          return true;
        }} />

      {/*
setUser
setUserConsentStatus
setUserDisagreeToAll
setUserStatus
setUserStatusSets
updateSelectedLanguage
*/}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    flexDirection: 'column',
  },
});
