import { EndUserCertificateInfoEx } from '../types/common';

interface Message<T = unknown> {
  sender: string;
  reciever: string;
  id: number;
  error: null;
  result: T
}
interface OutMessage<T = unknown> extends Message {
  result: T;
}
export interface InMessage<T = unknown> extends Message {
  cmd: string
  params: T,
}
class PostMessages {
  private bus = window.top;

  private target = window.location.search.split('&')[0].split('=')[1];

  private widgetName = 'EndUserSignWidget';

  private mainWindowName = 'EndUserSignWidgetConnector';

  public keyName = '';

  private resetCbs: Array<() => void> = [];

  private mockUsers = MOCK_USERS;

  constructor() {
    window.addEventListener('message', this.onMessage);
  }

  private sendMessage = (message: unknown) => {
    this.bus?.postMessage(message, this.target);
  };

  public sendKeyData = () => {
    const user = this.mockUsers[`[${this.keyName}]`]
    || { drfo: ['12121212'], edrpou: ['42424242'], fullName: ['Unknown Key fullName'] };
    const subjOrg = user.edrpou ? 'EPAM test' : 'Фізична особа';

    const data: OutMessage<Array<{ infoEx:Partial<EndUserCertificateInfoEx> }>> = {
      sender: this.widgetName,
      reciever: this.mainWindowName,
      id: 1,
      error: null,
      result: [
        {
          infoEx: {
            subjFullName: user.fullName || '',
            subjDRFOCode: user.drfo || '',
            subjEDRPOUCode: user.edrpou || '',
            subjOrg,
          },
        },
      ],
    };
    this.sendMessage(data);
  };

  private signData = (id: number) => {
    const message = {
      sender: this.widgetName,
      reciever: this.mainWindowName,
      id: id,
      cmd: 'SignData',
      error: null,
      result: this.keyName,
    };
    this.sendMessage(message);
  };

  private resetPrivateKey = () => {
    this.keyName = '';
    this.resetCbs.forEach((cb) => {
      cb();
    });
  };

  public onKeyReset = (cb: () => void) => {
    this.resetCbs.push(cb);
  };

  private onMessage = (event: MessageEvent<InMessage<string[]>>) => {
    if (event.origin !== this.target || !event.data) {
      return;
    }
    const { data } = event;
    if (data.sender !== this.mainWindowName || data.reciever !== this.widgetName ) {
      return;
    }
    switch (data.cmd) {
      case 'SignData':
        return this.signData(data.id);
      case 'ResetPrivateKey':
        return this.resetPrivateKey();
      default: {
        console.log('unknown command - ', data.cmd);
        return;
      }
    }
  };

}

export default new PostMessages();
export { PostMessages as PostMessagesClass };
