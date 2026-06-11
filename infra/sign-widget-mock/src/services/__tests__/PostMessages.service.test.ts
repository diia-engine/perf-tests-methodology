import { InMessage, PostMessagesClass } from '../PostMessages.service';

describe('PostMessages.service', () => {
  it('should call postMessage when sendKeyData called', () => {
    const PostMessagesService = new PostMessagesClass();
    const postMessage = jest.fn();
    (PostMessagesService as any).bus = { postMessage };
    PostMessagesService.sendKeyData();
    expect(postMessage).toHaveBeenCalled();
  });
  it('should call callback that given in onKeyReset method when resetPrivateKey called', () => {
    const PostMessagesService = new PostMessagesClass();
    const fn = jest.fn();
    PostMessagesService.onKeyReset(fn);
    (PostMessagesService as any).resetPrivateKey();
    expect(fn).toHaveBeenCalled();
  });
  it('should call signData when SignData event received', () => {
    const PostMessagesService = new PostMessagesClass();
    const anyPostMessageService = (PostMessagesService as any);
    const fn = jest.fn();
    const event: Partial<MessageEvent<InMessage<string[]>>> = { origin: anyPostMessageService.target, data: {
      cmd: 'SignData',
      id: 42,
      error: null,
      reciever: anyPostMessageService.widgetName,
      sender: anyPostMessageService.mainWindowName,
      params: ['hello'],
    } };
    anyPostMessageService.signData = fn;
    anyPostMessageService.onMessage(event);
    expect(fn).toHaveBeenCalledWith(42);
  });
  it('should call send message when signData called', () => {
    const PostMessagesService = new PostMessagesClass();
    const postMessage = jest.fn();
    (PostMessagesService as any).bus = { postMessage };
    const anyPostMessageService = (PostMessagesService as any);
    anyPostMessageService.bus = { postMessage };
    anyPostMessageService.signData();
    expect(postMessage).toHaveBeenCalled();
  });
  it('should call resetPrivateKey when SignData event received', () => {
    const PostMessagesService = new PostMessagesClass();
    const anyPostMessageService = (PostMessagesService as any);
    const fn = jest.fn();
    const event: Partial<MessageEvent<InMessage<string[]>>> = { origin: anyPostMessageService.target, data: {
      cmd: 'ResetPrivateKey',
      id: 42,
      error: null,
      reciever: anyPostMessageService.widgetName,
      sender: anyPostMessageService.mainWindowName,
      params: ['hello'],
    } };
    anyPostMessageService.resetPrivateKey = fn;
    anyPostMessageService.onMessage(event);
    expect(fn).toHaveBeenCalled();
  });
  it('should set correct subjOrg for user with edrpou', () => {
    const PostMessagesService = new PostMessagesClass();
    const anyPostMessageService = (PostMessagesService as any);
    anyPostMessageService.sendMessage = jest.fn();
    anyPostMessageService.mockUsers = {
      '[Key-6.dat]': { drfo: 1010101014, edrpou: 34554362, fullName: 'Сидоренко Василь Леонідович' },
      '[Key-6_cp_automation.dat]': { drfo: 1010101014, fullName: 'Сидоренко Василь Леонідович' },
    };
    anyPostMessageService.keyName = 'Key-6.dat';
    const data = {
      sender: 'EndUserSignWidget',
      reciever: 'EndUserSignWidgetConnector',
      id: 1,
      error: null,
      result: [
        {
          infoEx: {
            subjFullName: 'Сидоренко Василь Леонідович',
            subjDRFOCode: 1010101014,
            subjEDRPOUCode: 34554362,
            subjOrg: 'EPAM test',
          },
        },
      ],
    };
    anyPostMessageService.sendKeyData();
    expect(anyPostMessageService.sendMessage).toBeCalledWith(data);
  });
  it('should set correct subjOrg for user without edrpou', () => {
    const PostMessagesService = new PostMessagesClass();
    const anyPostMessageService = (PostMessagesService as any);
    anyPostMessageService.sendMessage = jest.fn();
    anyPostMessageService.mockUsers = {
      '[Key-6.dat]': { drfo: 1010101014, edrpou: 34554362, fullName: 'Сидоренко Василь Леонідович' },
      '[Key-6_cp_automation.dat]': { drfo: 1010101014, fullName: 'Сидоренко Василь Леонідович' },
    };
    anyPostMessageService.keyName = 'Key-6_cp_automation.dat';
    const data = {
      sender: 'EndUserSignWidget',
      reciever: 'EndUserSignWidgetConnector',
      id: 1,
      error: null,
      result: [
        {
          infoEx: {
            subjFullName: 'Сидоренко Василь Леонідович',
            subjDRFOCode: 1010101014,
            subjEDRPOUCode: '',
            subjOrg: 'Фізична особа',
          },
        },
      ],
    };
    anyPostMessageService.sendKeyData();
    expect(anyPostMessageService.sendMessage).toBeCalledWith(data);
  });
});
